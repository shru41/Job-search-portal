package com.jobapplication.dto;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class JobBasketDTO {

    private Long basketId;

    @NotNull(message = "Job seeker ID is required")
    @Min(value = 1, message = "Job seeker ID must be a positive number")
    @Column(name = "jobseeker_id")
    private Long jobSeekerId;

    @NotNull(message = "Job ID is required")
    @Min(value = 1, message = "Job ID must be a positive number")
    @Column(name = "job_id")
    private Long jobId;
    
    
//    private String title;
//    
//   
//    private  String companyName;
//     
//    
//    private String location;
//     
//   
//  private String experience;
//     
//  
//    private String salary;
//     

    // No-arg constructor
  

    // All-args constructor
  
    // Getters and Setters
    public Long getBasketId() {
        return basketId;
    }

//    public String getTitle() {
//		return title;
//	}
//
//	public void setTitle(String title) {
//		this.title = title;
//	}
//
//	public String getCompanyName() {
//		return companyName;
//	}
//
//	public void setCompanyName(String companyName) {
//		this.companyName = companyName;
//	}

//	public String getLocation() {
//		return location;
//	}
//
//	public void setLocation(String location) {
//		this.location = location;
//	}
//
//	public String getExperience() {
//		return experience;
//	}
//
//	public void setExperience(String experience) {
//		this.experience = experience;
//	}
//
//	public String getSalary() {
//		return salary;
//	}
//
//	public void setSalary(String salary) {
//		this.salary = salary;
//	}

	public JobBasketDTO(Long basketId,
			@NotNull(message = "Job seeker ID is required") @Min(value = 1, message = "Job seeker ID must be a positive number") Long jobSeekerId,
			@NotNull(message = "Job ID is required") @Min(value = 1, message = "Job ID must be a positive number") Long jobId
			) {
		super();
		this.basketId = basketId;
		this.jobSeekerId = jobSeekerId;
		this.jobId = jobId;
		
	}

	public void setBasketId(Long basketId) {
        this.basketId = basketId;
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

	@Override
	public String toString() {
		return "JobBasket [basketId=" + basketId + ", jobSeekerId=" + jobSeekerId + ", jobId=" + jobId 
				
				 + "]";
	}
}
   

	
