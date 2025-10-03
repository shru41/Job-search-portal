package com.jobapplication.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.jobapplication.entity.ApplicationStatus;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

public class ApplicationDTO {

	private Long applicationId;

    @NotNull(message = "Job ID is required")
    @Min(value = 1, message = "Job ID must be a positive number")
    private Long jobId;

    
    @Enumerated(EnumType.STRING)
    private ApplicationStatus status;
   
    private Long jobSeekerId;

 

    @NotNull(message = "Applied date is required")
    @PastOrPresent(message = "Applied date cannot be in the future")
    private LocalDate appliedDate;

    @NotNull(message = "employee id  is required")
    private Long employerId;

    
    private String jobSeekerEmail;

    public Long getEmployerId() {
		return employerId;
	}

	public void setEmployerId(Long employerId) {
		this.employerId = employerId;
	}

	// No-arg constructor
    public ApplicationDTO() {}

    // All-args constructor
    public ApplicationDTO(Long applicationId, Long jobId,ApplicationStatus status, Long jobSeekerId,
                         LocalDate appliedDate) {
        this.applicationId = applicationId;
        this.jobId = jobId;
        this.status=status;
        this.jobSeekerId = jobSeekerId;
        this.appliedDate = appliedDate;
       
    }

    // Getters and Setters
    public Long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
    }

    public Long getJobId() {
        return jobId;
    }

    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }

    public Long getJobSeekerId() {
        return jobSeekerId;
    }

    public void setJobSeekerId(Long jobSeekerId) {
        this.jobSeekerId = jobSeekerId;
    }

   

    public LocalDate getAppliedDate() {
        return appliedDate;
    }

    public void setAppliedDate(LocalDate appliedDate) {
        this.appliedDate = appliedDate;
    }

    @Override
    public String toString() {
        return "ApplicationDTO{" +
                "applicationId=" + applicationId +
                ", jobId=" + jobId +
                ", status=" + status +
                ", seekerId=" + jobSeekerId +
                 
                ", appliedDate=" + appliedDate +
                '}';
    }

	public String getJobSeekerEmail() {
		return jobSeekerEmail;
	}

	public void setJobSeekerEmail(String jobSeekerEmail) {
		this.jobSeekerEmail = jobSeekerEmail;
	}

	public ApplicationStatus getStatus() {
		return status;
	}

	public void setStatus(ApplicationStatus status) {
		this.status = status;
	}

	

	

}