package com.users.entity;

import jakarta.persistence.*;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "jobseeker")
public class JobSeeker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long jobSeekerId;

    
    private String name;
    private String email;
    private String address;
    private String contactNo;
    private String skillSet;
   // private String resumeLink;
    private int yearofexp;
  
    public JobSeeker() {
    }

   
    public JobSeeker(Map<String, Object> map) {
        
        this.email = (String) map.getOrDefault("email", "");
      
        this.address = (String) map.getOrDefault("address", "");
        this.contactNo = (String) map.getOrDefault("contactNo", "");
        this.skillSet = (String) map.getOrDefault("skillSet", "");
        //this.resumeLink = (String) map.getOrDefault("resumeLink", "");

        Object exp = map.get("yearofexp");
        this.yearofexp = exp instanceof Number ? ((Number) exp).intValue() : 0;


    }

   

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
    public int getYearofexp() {
        return yearofexp;
    }

    public void setYearofexp(int yearofexp) {
        this.yearofexp = yearofexp;
    }


}