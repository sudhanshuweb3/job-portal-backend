package com.jobportal.service;

import com.jobportal.entity.Application;
import com.jobportal.entity.CandidateProfile;
import com.jobportal.entity.Job;
import com.jobportal.entity.User;
import com.jobportal.enums.ApplicationStatus;
import com.jobportal.enums.JobStatus;
import com.jobportal.enums.Role;
import com.jobportal.exception.BadRequestException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.exception.UnauthorizedException;
import com.jobportal.repository.ApplicationRepository;
import com.jobportal.repository.CandidateProfileRepository;
import com.jobportal.repository.JobRepository;
import com.jobportal.security.CustomUserDetailsService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final CandidateProfileRepository candidateProfileRepository;
    private final CustomUserDetailsService userDetailsService;

    public ApplicationService(ApplicationRepository applicationRepository,
                             JobRepository jobRepository,
                             CandidateProfileRepository candidateProfileRepository,
                             CustomUserDetailsService userDetailsService) {
        this.applicationRepository = applicationRepository;
        this.jobRepository = jobRepository;
        this.candidateProfileRepository = candidateProfileRepository;
        this.userDetailsService = userDetailsService;
    }

    @Transactional
    public Application applyToJob(Long jobId, String coverLetter) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userDetailsService.getUserByEmail(email);

        // Verify user is a candidate
        if (user.getRole() != Role.CANDIDATE) {
            throw new BadRequestException("Only candidates can apply to jobs");
        }

        // Get candidate profile
        CandidateProfile profile = candidateProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found. Please create a profile first."));

        // Get job
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", jobId));

        // Check if job is open
        if (job.getStatus() != JobStatus.OPEN) {
            throw new BadRequestException("This job is no longer accepting applications");
        }

        // Check if already applied
        if (applicationRepository.existsByCandidateProfileIdAndJobId(profile.getId(), jobId)) {
            throw new BadRequestException("You have already applied to this job");
        }

        // Create application
        Application application = new Application();
        application.setJob(job);
        application.setCandidateProfile(profile);
        application.setCoverLetter(coverLetter);
        application.setStatus(ApplicationStatus.APPLIED);

        return applicationRepository.save(application);
    }

    @Transactional
    public Application updateApplicationStatus(Long applicationId, ApplicationStatus newStatus) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userDetailsService.getUserByEmail(email);

        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application", "id", applicationId));

        // Verify recruiter owns the job
        if (!application.getJob().getRecruiter().getId().equals(user.getId())) {
            throw new UnauthorizedException("You can only update applications for your own jobs");
        }

        // Validate status transition (optional but recommended)
        validateStatusTransition(application.getStatus(), newStatus);

        application.setStatus(newStatus);
        return applicationRepository.save(application);
    }

    @Transactional(readOnly = true)
    public List<Application> getApplicationsForJob(Long jobId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userDetailsService.getUserByEmail(email);

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", jobId));

        // Verify ownership
        if (!job.getRecruiter().getId().equals(user.getId())) {
            throw new UnauthorizedException("You can only view applications for your own jobs");
        }

        return applicationRepository.findByJobId(jobId);
    }

    private void validateStatusTransition(ApplicationStatus currentStatus, ApplicationStatus newStatus) {
        // Can't resurrect a rejected application
        if (currentStatus == ApplicationStatus.REJECTED && newStatus != ApplicationStatus.REJECTED) {
            throw new BadRequestException("Cannot change status of a rejected application");
        }

        // Can't go back from OFFERED
        if (currentStatus == ApplicationStatus.OFFERED &&
                (newStatus == ApplicationStatus.APPLIED || newStatus == ApplicationStatus.SHORTLISTED ||
                        newStatus == ApplicationStatus.INTERVIEW)) {
            throw new BadRequestException("Cannot move back from OFFERED status");
        }
    }
}
