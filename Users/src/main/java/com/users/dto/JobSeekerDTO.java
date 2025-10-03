package com.users.dto;
//
//
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.users.entity.Role;
import jakarta.persistence.*;
//
//
//public class JobSeekerDTO {
//
//    
//    private Long jobSeekerId;
//
////    @JsonIgnore
//    private String name;
//    private String email;
//   
//    private String address;
//    private String contactNo;
//
//    private String skillSet;
//    private String resumeLink;
//    private int yearrofexp;
//    
//    public int getYearrofexp() {
//		return yearrofexp;
//	}
//
//	public void setYearrofexp(int yearrofexp) {
//		this.yearrofexp = yearrofexp;
//	}
//
//	
//    private Role role = Role.JOBSEEKER;
//
//	public Long getJobSeekerId() {
//		return jobSeekerId;
//	}
//
//	public void setJobSeekerId(Long jobSeekerId) {
//		this.jobSeekerId = jobSeekerId;
//	}
//
//	public String getName() {
//		return name;
//	}
//
//	public void setName(String name) {
//		this.name = name;
//	}
//
//	public String getEmail() {
//		return email;
//	}
//
//	public void setEmail(String email) {
//		this.email = email;
//	}
//
//	
//
//	public String getAddress() {
//		return address;
//	}
//
//	public void setAddress(String address) {
//		this.address = address;
//	}
//
//	public String getContactNo() {
//		return contactNo;
//	}
//
//	public void setContactNo(String contactNo) {
//		this.contactNo = contactNo;
//	}
//
//	public String getSkillSet() {
//		return skillSet;
//	}
//
//	public void setSkillSet(String skillSet) {
//		this.skillSet = skillSet;
//	}
//
//	public String getResumeLink() {
//		return resumeLink;
//	}
//
//	public void setResumeLink(String resumeLink) {
//		this.resumeLink = resumeLink;
//	}
//
//	public Role getRole() {
//		return role;
//	}
//
//	public void setRole(Role role) {
//		this.role = role;
//	}
//
//	
//
//	
//
//
//
//  // Getters and Setters
//}




public class JobSeekerDTO {
	

    private Long jobSeekerId;
   
	private String name;
    private String email;
    private String address;
    private String contactNo;
    private String skillSet;
   // private String resumeLink;
    private int yearofExp;
    
    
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
	 * public String getResumeLink() { return resumeLink; } public void
	 * setResumeLink(String resumeLink) { this.resumeLink = resumeLink; }
	 */
	public int getYearofExp() {
		return yearofExp;
	}
	public void setYearofExp(int yearofExp) {
		this.yearofExp = yearofExp;
	}
	 public Long getJobSeekerId() {
			return jobSeekerId;
		}
		public void setJobSeekerId(Long jobSeekerId) {
			this.jobSeekerId = jobSeekerId;
		}
}