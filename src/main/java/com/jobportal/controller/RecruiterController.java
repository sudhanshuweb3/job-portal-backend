package com.jobportal.controller;

import com.jobportal.dto.ApplicationStatusRequest;
import com.jobportal.dto.JobRequest;
import com.jobportal.entity.Application;
import com.jobportal.entity.Job;
import com.jobportal.service.ApplicationService;
import com.jobportal.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recruiter")
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Recruiter", description = "Recruiter job posting and application management endpoints")
public class RecruiterController {

    private final JobService jobService;
    private final ApplicationService applicationService;

    public RecruiterController(JobService jobService, ApplicationService applicationService) {
        this.jobService = jobService;
        this.applicationService = applicationService;
    }

    @PostMapping("/jobs")
    @Operation(summary = "Create job posting", description = "Post a new job opening")
    public ResponseEntity<Job> createJob(@Valid @RequestBody JobRequest request) {
        Job job = jobService.createJob(request);
        return ResponseEntity.ok(job);
    }

    @PutMapping("/jobs/{id}")
    @Operation(summary = "Update job posting", description = "Update existing job posting")
    public ResponseEntity<Job> updateJob(@PathVariable Long id, @Valid @RequestBody JobRequest request) {
        Job job = jobService.updateJob(id, request);
        return ResponseEntity.ok(job);
    }

    @PostMapping("/jobs/{id}/close")
    @Operation(summary = "Close job posting", description = "Mark job as closed and stop accepting applications")
    public ResponseEntity<Void> closeJob(@PathVariable Long id) {
        jobService.closeJob(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/jobs")
    @Operation(summary = "Get my jobs", description = "Retrieve all jobs posted by the recruiter")
    public ResponseEntity<List<Job>> getMyJobs() {
        List<Job> jobs = jobService.getMyJobs();
        return ResponseEntity.ok(jobs);
    }

    @GetMapping("/jobs/{jobId}/applications")
    @Operation(summary = "Get applications for job", description = "Retrieve all applications for a specific job")
    public ResponseEntity<List<Application>> getApplicationsForJob(@PathVariable Long jobId) {
        List<Application> applications = applicationService.getApplicationsForJob(jobId);
        return ResponseEntity.ok(applications);
    }

    @PutMapping("/applications/{id}/status")
    @Operation(summary = "Update application status", description = "Update the status of a job application")
    public ResponseEntity<Application> updateApplicationStatus(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationStatusRequest request) {
        Application application = applicationService.updateApplicationStatus(id, request.getStatus());
        return ResponseEntity.ok(application);
    }
}
