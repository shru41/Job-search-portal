package com.job.dto;

import com.job.entity.Role;

import jakarta.persistence.*;


public class JobSeekerDTO {

    
    private Long jobSeekerId;

    private String name;
    private String email;
    private String password;
    private String address;
    private String contactNo;

    private String skillSet;
    //private String resumeLink;
    private int yearofexp;
    
    public int getYearrofexp() {
		return yearofexp;
	}

	public void setYearrofexp(int yearofexp) {
		this.yearofexp = yearofexp;
	}

	
    private Role role = Role.JOBSEEKER;

	public Long getJobSeekerId() {
		return jobSeekerId;
	}

	public void setJobSeekerId(Long jobSeekerId) {
		this.jobSeekerId = jobSeekerId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getContactNo() {
		return contactNo;
	}

	public void setContactNo(String contactNo) {
		this.contactNo = contactNo;
	}

	public String getSkillSet() {
		return skillSet;
	}

	public void setSkillSet(String skillSet) {
		this.skillSet = skillSet;
	}

	/*
	 * public String getResumeLink() { return resumeLink; }
	 * 
	 * public void setResumeLink(String resumeLink) { this.resumeLink = resumeLink;
	 * }
	 */

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}

	

	



    // Getters and Setters
}