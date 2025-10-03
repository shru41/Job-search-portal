
package com.users.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.users.entity.Role;

public class EmployerDTO {

    private Long employerId;
    private String email;
    
    
    private String address;
    
   
    
    private String companyName;
    


   

	public Long getEmployerId() {
        return employerId;
    }

    public void setEmployerId(Long employerId) {
        this.employerId = employerId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

  

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

   

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	
}