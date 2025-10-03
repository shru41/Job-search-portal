package com.users.entity;

import java.util.Map;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "employer")
public class Employer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long employerId;

    @NotBlank
    private String name;

    @NotBlank
    private String email;

    

    @NotBlank
    private String companyName;

   
    
    private String address;

    // ✅ Required by Hibernate
    public Employer() {
    }

    // ✅ Used for payload-based construction
    public Employer(Map<String, Object> payload) {
        this.name = (String) payload.getOrDefault("name", "");
        this.email = (String) payload.getOrDefault("username", "");

        this.companyName = (String) payload.getOrDefault("companyName", "");
        this.address = (String) payload.getOrDefault("address", "");

    }

	public Long getEmployerId() { return employerId; }
    public void setEmployerId(Long employerId) { this.employerId = employerId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
  
	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}
    
    

	
}