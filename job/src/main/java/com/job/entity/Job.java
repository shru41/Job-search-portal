package com.job.entity;



import jakarta.persistence.*;
import java.util.List;



@Entity
@Table(name = "jobs")
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long jobId;

    private String title;
    private String location;
    private String description;
    private String experience;
    private Double salary;
  

	private String noticePeriod;
    
    private  String jobtype;


    private Long employerId;
    
    private String companyName;

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    // Constructors
    public Job() {
    }

    public Job(Long jobId, String title, String location, String description, String experience,
               Double salary, String noticePeriod,String jobtype,String companyName,
               Long employerId) {
        this.jobId = jobId;
        this.title = title;
        this.location = location;
        this.description = description;
        this.experience = experience;
        this.salary = salary;
        this.noticePeriod = noticePeriod;
        this.jobtype=jobtype;
      
        this.companyName=companyName;
        this.employerId = employerId;
        
    }

    public String getJobtype() {
		return jobtype;
	}

	public void setJobtype(String jobtype) {
		this.jobtype = jobtype;
	}

	// Getters and Setters
    public Long getJobId() {
        return jobId;
    }

    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getExperience() {
        return experience;
    }

    public void setExperience(String experience) {
        this.experience = experience;
    }

    public Double getSalary() {
        return salary;
    }

    public void setSalary(Double salary) {
        this.salary = salary;
    }

    public String getNoticePeriod() {
        return noticePeriod;
    }

    public void setNoticePeriod(String noticePeriod) {
        this.noticePeriod = noticePeriod;
    }

   
    

    public Long getEmployerId() {
        return employerId;
    }

    public void setEmployerId(Long employerId) {
        this.employerId = employerId;
    }

	
	

	
}