package com.youtube.jwt.dto;

import java.util.Set;

public class UserDTO {
	
	
    private String userName;
    private String userType;
    private Set<String> roles;
    // ✅ Injected from JWT

	// NEW FIELDS
    private String userFirstName;
    
    private String userLastName;
   
    public String getUserName() {
        return userName;
    }

    public UserDTO() {
    	
    }
    public UserDTO(String userName, String userFirstName, String userLastName, Set<String> roles) {
        this.userName = userName;
        this.userFirstName = userFirstName;
        this.userLastName = userLastName;
        this.roles = roles;
    }
    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserType() {
        return userType;
    }

    public void setUserType(String userType) {
        this.userType = userType;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public void setRoles(Set<String> roles) {
        this.roles = roles;
    }

    public String getUserFirstName() {
        return userFirstName;
    }

    public void setUserFirstName(String userFirstName) {
        this.userFirstName = userFirstName;
    }

    public String getUserLastName() {
        return userLastName;
    }

    public void setUserLastName(String userLastName) {
        this.userLastName = userLastName;
    }
}