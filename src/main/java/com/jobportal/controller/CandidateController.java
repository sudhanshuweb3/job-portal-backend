package com.jobportal.controller;

import com.jobportal.dto.ApplicationRequest;
import com.jobportal.dto.ApplicationResponse;
import com.jobportal.dto.CandidateProfileRequest;
import com.jobportal.entity.Application;
import com.jobportal.entity.CandidateProfile;
import com.jobportal.service.ApplicationService;
import com.jobportal.service.CandidateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/candidate")
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Candidate", description = "Candidate profile and application management endpoints")
public class CandidateController {

    private final CandidateService candidateService;
    private final ApplicationService applicationService;

    public CandidateController(CandidateService candidateService, ApplicationService applicationService) {
        this.candidateService = candidateService;
        this.applicationService = applicationService;
    }

    @PostMapping("/profile")
    @Operation(summary = "Create candidate profile", description = "Create a new candidate profile with skills, experience, and education")
    public ResponseEntity<CandidateProfile> createProfile(@Valid @RequestBody CandidateProfileRequest request) {
        CandidateProfile profile = candidateService.createProfile(request);
        return ResponseEntity.ok(profile);
    }

    @PutMapping("/profile")
    @Operation(summary = "Update candidate profile", description = "Update existing candidate profile")
    public ResponseEntity<CandidateProfile> updateProfile(@Valid @RequestBody CandidateProfileRequest request) {
        CandidateProfile profile = candidateService.updateProfile(request);
        return ResponseEntity.ok(profile);
    }

    @GetMapping("/profile")
    @Operation(summary = "Get my profile", description = "Retrieve authenticated candidate's profile")
    public ResponseEntity<CandidateProfile> getMyProfile() {
        CandidateProfile profile = candidateService.getMyProfile();
        return ResponseEntity.ok(profile);
    }

    @PostMapping("/resume")
    @Operation(summary = "Upload resume", description = "Upload resume file (PDF, DOC, DOCX)")
    public ResponseEntity<CandidateProfile> uploadResume(@RequestParam("file") MultipartFile file) {
        CandidateProfile profile = candidateService.uploadResume(file);
        return ResponseEntity.ok(profile);
    }

    @PostMapping("/apply/{jobId}")
    @Operation(summary = "Apply to job", description = "Submit application to a job posting")
    public ResponseEntity<Application> applyToJob(
            @PathVariable Long jobId,
            @Valid @RequestBody ApplicationRequest request) {
        Application application = applicationService.applyToJob(jobId, request.getCoverLetter());
        return ResponseEntity.ok(application);
    }

    @GetMapping("/applications")
    @Operation(summary = "Get my applications", description = "Retrieve all applications submitted by the candidate")
    public ResponseEntity<List<ApplicationResponse>> getMyApplications() {
        List<ApplicationResponse> applications = candidateService.getMyApplications();
        return ResponseEntity.ok(applications);
    }
}
