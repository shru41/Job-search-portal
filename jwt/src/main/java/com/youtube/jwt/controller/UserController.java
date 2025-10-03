package com.youtube.jwt.controller;

import com.youtube.jwt.entity.User;
import com.youtube.jwt.service.UserService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostConstruct
    public void initRoleAndUser() {
        userService.initRoleAndUser();
    }

    @PostMapping("/registerNewUser")
    public User registerNewUser(@RequestBody User user) {
        return userService.registerNewUser(user);
    }

    @GetMapping("/forAdmin")
    @PreAuthorize("hasRole('Admin')")
    public String forAdmin() {
        return "This URL is only accessible to Admins";
    }

    @GetMapping("/forEmployer")
    @PreAuthorize("hasRole('Employer')")
    public String forEmployer() {
        return "This URL is only accessible to Employers";
    }

    @GetMapping("/forJobSeeker")
    @PreAuthorize("hasRole('JobSeeker')")
    public String forJobSeeker() {
        return "This URL is only accessible to JobSeekers";
    }
}