package com.jobapplication.controller;

import com.jobapplication.client.JobFeignClient;
import com.jobapplication.client.UserFeignClient;
import com.jobapplication.client.JwtValidationClient;
import com.jobapplication.dto.JobDTO;
import com.jobapplication.dto.JobSeekerDTO;
import com.jobapplication.dto.UserDTO;
import com.jobapplication.entity.JobBasket;
import com.jobapplication.service.JobBasketService;

import feign.FeignException;

import com.jobapplication.exception.ApplicationNotFoundException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@RestController
@RequestMapping("/jobbasket")
@CrossOrigin
public class JobBasketController {

    private static final Logger logger = LoggerFactory.getLogger(JobBasketController.class);

    @Autowired
    private JobFeignClient jobFeignClient;
    @Autowired
    private UserFeignClient userFeignClient;
    @Autowired 
    private JwtValidationClient jwtValidationClient;
    @Autowired 
    private JobBasketService jobBasketService;

    // ✅ Token validation
    private UserDTO validateToken(String token) {
        ResponseEntity<UserDTO> response = jwtValidationClient.validateToken(token);
        UserDTO user = response.getBody();
        if (user == null || user.getUserName() == null || user.getRoles() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired token");
        }
        return user;
    }

    // ✅ Role check
    private boolean isAuthorized(UserDTO user, String... allowedRoles) {
        Set<String> roles = user.getRoles();
        return roles.contains("Admin") || Arrays.stream(allowedRoles).anyMatch(roles::contains);
    }

   
    
    @GetMapping("/view")
    public ResponseEntity<?> viewJobsFromBasket(@RequestHeader("Authorization") String token) {
        UserDTO user = validateToken(token);
        if (!isAuthorized(user, "JobSeeker")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        String jobSeekerEmail = user.getUserName();

        // 🔍 Resolve jobSeekerId via Feign
        ResponseEntity<JobSeekerDTO> profileResponse = userFeignClient.getJobSeekerByEmail(jobSeekerEmail, token);
        JobSeekerDTO profile = profileResponse.getBody();

        if (profile == null || profile.getJobSeekerId() == null) {
            logger.error("Failed to resolve jobSeekerId for email {}", jobSeekerEmail);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Unable to resolve jobSeekerId from email");
        }

        Long jobSeekerId = profile.getJobSeekerId();
        List<JobDTO> jobs = jobBasketService.viewJobBasket(jobSeekerId, token);

        return jobs.isEmpty()
            ? ResponseEntity.status(HttpStatus.NO_CONTENT).body("Basket is empty")
            : ResponseEntity.ok(jobs);
    }

    // ➕ Add job to basket (JobSeeker only)
    //back to original
    @PostMapping("/add/{jobId}")
    public ResponseEntity<?> addJobToBasket(@RequestHeader("Authorization") String token,
                                            @PathVariable Long jobId) {
        UserDTO user = validateToken(token);
        if (!isAuthorized(user, "JobSeeker")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }
        
        String jobSeekerEmail = user.getUserName();

        ResponseEntity<JobSeekerDTO> profileResponse = userFeignClient.getJobSeekerByEmail(jobSeekerEmail, token);
        JobSeekerDTO profile = profileResponse.getBody();

      // Long jobSeekerId = user.getUserId();
        Long jobSeekerId = profile.getJobSeekerId();
        jobBasketService.addToBasket(jobSeekerId, jobId);
        return ResponseEntity.ok("Job added to basket");
    }

//    
//    @PostMapping("/add/{jobId}")
//    public ResponseEntity<?> addJobToBasket(@RequestHeader("Authorization") String token,
//                                            @PathVariable Long jobId) {
//        UserDTO user = validateToken(token);
//        if (!isAuthorized(user, "JobSeeker")) {
//            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
//        }
//
//        try {
//            // 🔍 Resolve JobSeeker identity
//            String jobSeekerEmail = user.getUserName();
//            ResponseEntity<JobSeekerDTO> profileResponse = userFeignClient.getJobSeekerByEmail(jobSeekerEmail, token);
//            JobSeekerDTO profile = profileResponse.getBody();
//
//            if (profile == null || profile.getJobSeekerId() == null) {
//                logger.error("Failed to resolve jobSeekerId for email {}", jobSeekerEmail);
//                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Unable to resolve jobSeekerId");
//            }
//
//            Long jobSeekerId = profile.getJobSeekerId();
//
//            // 🔍 Fetch job details via Feign
//            JobDTO jobResponse = jobFeignClient.getJobById(jobId, token);
//            JobDTO jobDTO = jobResponse.getBody();
//
//            if (jobDTO == null || jobDTO.getTitle() == null || jobDTO.getCompanyName() == null) {
//                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Job details not found");
//            }
//
//            // ✅ Delegate to service
//            JobBasket basket = jobBasketService.addToBasket(jobSeekerId, jobDTO);
//            return ResponseEntity.status(HttpStatus.CREATED).body(basket);
//
//        } catch (FeignException.NotFound e) {
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Job or JobSeeker not found");
//        } catch (Exception e) {
//            logger.error("Error adding job to basket", e);
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error adding job to basket");
//        }
//    }
    @DeleteMapping("/remove/{basketId}")
    public ResponseEntity<?> removeJobFromBasket(@RequestHeader("Authorization") String token,
                                                 @PathVariable Long basketId) {
        UserDTO user = validateToken(token);
        if (!isAuthorized(user, "JobSeeker")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        try {
            jobBasketService.removeJobFromBasket(basketId);
            return ResponseEntity.ok("Job removed from basket");
        } catch (ApplicationNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Basket item not found");
        } catch (Exception e) {
            logger.error("Unexpected error removing job from basket", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error removing job");
        }
    }

    // 👤 View JobSeeker profile using Feign
    @GetMapping("/profile/jobseeker")
    public ResponseEntity<?> getJobSeekerProfile(@RequestHeader("Authorization") String token) {
        UserDTO user = validateToken(token);
        if (!isAuthorized(user, "JobSeeker", "Admin")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        Long jobSeekerId = user.getUserId();
        JobSeekerDTO seeker = userFeignClient.getJobSeeker(jobSeekerId, token).getBody();
        return seeker == null
            ? ResponseEntity.status(HttpStatus.NOT_FOUND).body("JobSeeker not found")
            : ResponseEntity.ok(seeker);
    }

}