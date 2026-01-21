package com.jobportal.service;

import com.jobportal.dto.ApplicationResponse;
import com.jobportal.dto.CandidateProfileRequest;
import com.jobportal.dto.EducationDTO;
import com.jobportal.dto.WorkExperienceDTO;
import com.jobportal.entity.*;
import com.jobportal.enums.Role;
import com.jobportal.exception.BadRequestException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.repository.ApplicationRepository;
import com.jobportal.repository.CandidateProfileRepository;
import com.jobportal.repository.SkillRepository;
import com.jobportal.repository.UserRepository;
import com.jobportal.security.CustomUserDetailsService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CandidateService {

    private final CandidateProfileRepository candidateProfileRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final ApplicationRepository applicationRepository;
    private final FileStorageService fileStorageService;
    private final CustomUserDetailsService userDetailsService;

    public CandidateService(CandidateProfileRepository candidateProfileRepository,
                           UserRepository userRepository,
                           SkillRepository skillRepository,
                           ApplicationRepository applicationRepository,
                           FileStorageService fileStorageService,
                           CustomUserDetailsService userDetailsService) {
        this.candidateProfileRepository = candidateProfileRepository;
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
        this.applicationRepository = applicationRepository;
        this.fileStorageService = fileStorageService;
        this.userDetailsService = userDetailsService;
    }

    @Transactional
    public CandidateProfile createProfile(CandidateProfileRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userDetailsService.getUserByEmail(email);

        // Verify user is a candidate
        if (user.getRole() != Role.CANDIDATE) {
            throw new BadRequestException("Only candidates can create a profile");
        }

        // Check if profile already exists
        if (candidateProfileRepository.existsByUserId(user.getId())) {
            throw new BadRequestException("Candidate profile already exists");
        }

        CandidateProfile profile = new CandidateProfile();
        profile.setUser(user);
        profile.setFullName(request.getFullName());
        profile.setPhone(request.getPhone());
        profile.setLocation(request.getLocation());
        profile.setSummary(request.getSummary());
        profile.setYearsOfExperience(request.getYearsOfExperience());

        // Add skills
        if (request.getSkills() != null && !request.getSkills().isEmpty()) {
            Set<Skill> skills = getOrCreateSkills(request.getSkills());
            profile.setSkills(skills);
        }

        // Add work experiences
        if (request.getWorkExperiences() != null) {
            for (WorkExperienceDTO dto : request.getWorkExperiences()) {
                WorkExperience experience = new WorkExperience();
                experience.setCompany(dto.getCompany());
                experience.setTitle(dto.getTitle());
                experience.setStartDate(dto.getStartDate());
                experience.setEndDate(dto.getEndDate());
                experience.setDescription(dto.getDescription());
                profile.addWorkExperience(experience);
            }
        }

        // Add education
        if (request.getEducations() != null) {
            for (EducationDTO dto : request.getEducations()) {
                Education education = new Education();
                education.setInstitution(dto.getInstitution());
                education.setDegree(dto.getDegree());
                education.setField(dto.getField());
                education.setGraduationYear(dto.getGraduationYear());
                profile.addEducation(education);
            }
        }

        return candidateProfileRepository.save(profile);
    }

    @Transactional
    public CandidateProfile updateProfile(CandidateProfileRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userDetailsService.getUserByEmail(email);

        CandidateProfile profile = candidateProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found"));

        profile.setFullName(request.getFullName());
        profile.setPhone(request.getPhone());
        profile.setLocation(request.getLocation());
        profile.setSummary(request.getSummary());
        profile.setYearsOfExperience(request.getYearsOfExperience());

        // Update skills
        if (request.getSkills() != null) {
            Set<Skill> skills = getOrCreateSkills(request.getSkills());
            profile.setSkills(skills);
        }

        // Clear and re-add work experiences
        profile.getWorkExperiences().clear();
        if (request.getWorkExperiences() != null) {
            for (WorkExperienceDTO dto : request.getWorkExperiences()) {
                WorkExperience experience = new WorkExperience();
                experience.setCompany(dto.getCompany());
                experience.setTitle(dto.getTitle());
                experience.setStartDate(dto.getStartDate());
                experience.setEndDate(dto.getEndDate());
                experience.setDescription(dto.getDescription());
                profile.addWorkExperience(experience);
            }
        }

        // Clear and re-add education
        profile.getEducations().clear();
        if (request.getEducations() != null) {
            for (EducationDTO dto : request.getEducations()) {
                Education education = new Education();
                education.setInstitution(dto.getInstitution());
                education.setDegree(dto.getDegree());
                education.setField(dto.getField());
                education.setGraduationYear(dto.getGraduationYear());
                profile.addEducation(education);
            }
        }

        return candidateProfileRepository.save(profile);
    }

    @Transactional
    public CandidateProfile uploadResume(MultipartFile file) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userDetailsService.getUserByEmail(email);

        CandidateProfile profile = candidateProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found"));

        // Delete old resume if exists
        if (profile.getResumePath() != null) {
            fileStorageService.deleteFile(profile.getResumePath());
        }

        // Store new resume
        String filePath = fileStorageService.storeFile(file);
        profile.setResumePath(filePath);

        return candidateProfileRepository.save(profile);
    }

    @Transactional(readOnly = true)
    public CandidateProfile getMyProfile() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userDetailsService.getUserByEmail(email);

        return candidateProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found"));
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getMyApplications() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userDetailsService.getUserByEmail(email);

        CandidateProfile profile = candidateProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found"));

        List<Application> applications = applicationRepository.findByCandidateProfileId(profile.getId());

        return applications.stream().map(app -> {
            ApplicationResponse response = new ApplicationResponse();
            response.setId(app.getId());
            response.setJobId(app.getJob().getId());
            response.setJobTitle(app.getJob().getTitle());
            response.setCompanyName(app.getJob().getRecruiter().getEmail()); // Or company name if available
            response.setStatus(app.getStatus());
            response.setAppliedAt(app.getAppliedAt());
            response.setUpdatedAt(app.getUpdatedAt());
            return response;
        }).collect(Collectors.toList());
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
