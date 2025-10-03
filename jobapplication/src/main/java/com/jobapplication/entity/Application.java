package com.jobapplication.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

@Entity
@Table(name = "applications")
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long applicationId;

    @NotNull(message = "Job seeker ID is required")
    @Min(value = 1, message = "Job seeker ID must be a positive number")
    private Long jobSeekerId;

    @NotNull(message = "Job ID is required")
    @Min(value = 1, message = "Job ID must be a positive number")
    private Long jobId;

    @Enumerated(EnumType.STRING)
    private ApplicationStatus status; // APPLIED / SHORTLISTED / REJECTED

    @NotNull(message = "Applied date is required")
    @PastOrPresent(message = "Applied date cannot be in the future")
    private LocalDate appliedDate;

    private Long employerId;
    
   

	private String jobSeekerEmail;

    // Constructors
    public Application() {}

    public Application(Long applicationId, Long jobSeekerId, Long jobId,
                       ApplicationStatus status, LocalDate appliedDate, Long employerId) {
        this.applicationId = applicationId;
        this.jobSeekerId = jobSeekerId;
        this.jobId = jobId;
        this.status = status;
        this.appliedDate = appliedDate;
        this.employerId = employerId;
    }

    // Getters and Setters
    public Long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
    }

    public String getJobSeekerEmail() {
		return jobSeekerEmail;
	}

	public void setJobSeekerEmail(String jobSeekerEmail) {
		this.jobSeekerEmail = jobSeekerEmail;
	}
    public Long getJobSeekerId() {
        return jobSeekerId;
    }

    public void setJobSeekerId(Long jobSeekerId) {
        this.jobSeekerId = jobSeekerId;
    }

    public Long getJobId() {
        return jobId;
    }

    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }

  

    public ApplicationStatus getStatus() {
		return status;
	}

	public void setStatus(ApplicationStatus status) {
		this.status = status;
	}

	public LocalDate getAppliedDate() {
        return appliedDate;
    }

    public void setAppliedDate(LocalDate appliedDate) {
        this.appliedDate = appliedDate;
    }

    public Long getEmployerId() {
        return employerId;
    }

    public void setEmployerId(Long employerId) {
        this.employerId = employerId;
    }

    @Override
    public String toString() {
        return "Application{" +
                "applicationId=" + applicationId +
                ", jobSeekerId=" + jobSeekerId +
                ", jobId=" + jobId +
                ", status=" + status +
                ", appliedDate=" + appliedDate +
                ", employerId=" + employerId +
                ", jobSeekerEmail='" + jobSeekerEmail + '\'' +
                '}';
    }

	
}