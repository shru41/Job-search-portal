package com.job.dto;

public class EmployerDTO {

    private Long employerId;
    private String name;
    private String email;
    private String location;
    private String contactNo;
    private String companyName;
    private String role;
    

    // Constructors
    public EmployerDTO() {}

    public EmployerDTO(Long employerId, String name, String email, String location,
                       String contactNo, String companyName, String role) {
        this.employerId = employerId;
        this.name = name;
        this.email = email;
        this.location = location;
        this.contactNo = contactNo;
        this.companyName = companyName;
        this.role = role;
    }

    // Getters and Setters
    public Long getEmployerId() {
        return employerId;
    }

    public void setEmployerId(Long employerId) {
        this.employerId = employerId;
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

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getContactNo() {
        return contactNo;
    }

    public void setContactNo(String contactNo) {
        this.contactNo = contactNo;
    }

  

    public String getCompanyName() {
		return companyName;
	}

	public void setCompanyName(String companyName) {
		this.companyName = companyName;
	}

	public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}