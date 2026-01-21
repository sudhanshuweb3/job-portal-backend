package com.jobportal.dto;

import com.jobportal.enums.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

public class ApplicationStatusRequest {

    @NotNull(message = "Status is required")
    private ApplicationStatus status;

    // Constructors

    public ApplicationStatusRequest() {
    }

    public ApplicationStatusRequest(ApplicationStatus status) {
        this.status = status;
    }

    // Getters and Setters

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }
}
