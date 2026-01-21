package com.jobportal.service;

import com.jobportal.dto.JobRequest;
import com.jobportal.entity.Job;
import com.jobportal.entity.Skill;
import com.jobportal.entity.User;
import com.jobportal.enums.JobStatus;
import com.jobportal.enums.Role;
import com.jobportal.exception.BadRequestException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.exception.UnauthorizedException;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.SkillRepository;
import com.jobportal.security.CustomUserDetailsService;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final SkillRepository skillRepository;
    private final CustomUserDetailsService userDetailsService;

    public JobService(JobRepository jobRepository,
                     SkillRepository skillRepository,
                     CustomUserDetailsService userDetailsService) {
        this.jobRepository = jobRepository;
        this.skillRepository = skillRepository;
        this.userDetailsService = userDetailsService;
    }

    @Transactional
    public Job createJob(JobRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userDetailsService.getUserByEmail(email);

        if (user.getRole() != Role.RECRUITER) {
            throw new BadRequestException("Only recruiters can create jobs");
        }

        Job job = new Job();
        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setLocation(request.getLocation());
        job.setSalaryMin(request.getSalaryMin());
        job.setSalaryMax(request.getSalaryMax());
        job.setExperienceRequired(request.getExperienceRequired());
        job.setRecruiter(user);
        job.setStatus(JobStatus.OPEN);
        job.setPostedAt(LocalDateTime.now());

        // Add skills
        if (request.getRequiredSkills() != null && !request.getRequiredSkills().isEmpty()) {
            Set<Skill> skills = getOrCreateSkills(request.getRequiredSkills());
            job.setRequiredSkills(skills);
        }

        return jobRepository.save(job);
    }

    @Transactional
    public Job updateJob(Long id, JobRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userDetailsService.getUserByEmail(email);

        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", id));

        // Verify ownership
        if (!job.getRecruiter().getId().equals(user.getId())) {
            throw new UnauthorizedException("You can only update your own jobs");
        }

        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setLocation(request.getLocation());
        job.setSalaryMin(request.getSalaryMin());
        job.setSalaryMax(request.getSalaryMax());
        job.setExperienceRequired(request.getExperienceRequired());

        // Update skills
        if (request.getRequiredSkills() != null) {
            Set<Skill> skills = getOrCreateSkills(request.getRequiredSkills());
            job.setRequiredSkills(skills);
        }

        return jobRepository.save(job);
    }

    @Transactional
    public void closeJob(Long id) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userDetailsService.getUserByEmail(email);

        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", id));

        // Verify ownership
        if (!job.getRecruiter().getId().equals(user.getId())) {
            throw new UnauthorizedException("You can only close your own jobs");
        }

        job.setStatus(JobStatus.CLOSED);
        job.setClosedAt(LocalDateTime.now());
        jobRepository.save(job);
    }

    @Transactional(readOnly = true)
    public List<Job> getMyJobs() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userDetailsService.getUserByEmail(email);

        return jobRepository.findByRecruiterId(user.getId());
    }

    @Transactional(readOnly = true)
    public Job getJobById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", id));
    }

    @Transactional(readOnly = true)
    public Page<Job> searchJobs(String skills, String location, BigDecimal minSalary,
                                BigDecimal maxSalary, Integer minExperience, Integer maxExperience,
                                Pageable pageable) {
        Specification<Job> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Only show OPEN jobs
            predicates.add(cb.equal(root.get("status"), JobStatus.OPEN));

            // Filter by location
            if (location != null && !location.isEmpty()) {
                predicates.add(cb.like(cb.lower(root.get("location")),
                        "%" + location.toLowerCase() + "%"));
            }

            // Filter by skills
            if (skills != null && !skills.isEmpty()) {
                Join<Job, Skill> skillJoin = root.join("requiredSkills");
                predicates.add(cb.like(cb.lower(skillJoin.get("name")),
                        "%" + skills.toLowerCase() + "%"));
            }

            // Filter by salary
            if (minSalary != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("salaryMin"), minSalary));
            }
            if (maxSalary != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("salaryMax"), maxSalary));
            }

            // Filter by experience
            if (minExperience != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("experienceRequired"), minExperience));
            }
            if (maxExperience != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("experienceRequired"), maxExperience));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return jobRepository.findAll(spec, pageable);
    }

    private Set<Skill> getOrCreateSkills(Set<String> skillNames) {
        Set<Skill> skills = new HashSet<>();
        for (String skillName : skillNames) {
            Skill skill = skillRepository.findByNameIgnoreCase(skillName.trim())
                    .orElseGet(() -> {
                        Skill newSkill = new Skill(skillName.trim());
                        return skillRepository.save(newSkill);
                    });
            skills.add(skill);
        }
        return skills;
    }
}
