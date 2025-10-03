
package com.jobapplication.controller;

import com.jobapplication.client.JobFeignClient;
import com.jobapplication.client.UserFeignClient;
import com.jobapplication.client.MessageFeignClient;
import com.jobapplication.client.JwtValidationClient;
import com.jobapplication.dto.*;
import com.jobapplication.entity.Application;
import com.jobapplication.entity.ApplicationStatus;
import com.jobapplication.exception.ApplicationNotFoundException;
import com.jobapplication.service.ApplicationService;
import com.jobapplication.util.ApplicationMapper;


import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/applications")
@CrossOrigin
public class ApplicationController {

    private static final Logger logger = LoggerFactory.getLogger(ApplicationController.class);

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private JobFeignClient jobFeignClient;

    @Autowired
    private UserFeignClient userFeignClient;

    @Autowired
    private MessageFeignClient messageFeignClient;

    @Autowired
    private JwtValidationClient jwtValidationClient;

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
        return Arrays.stream(allowedRoles).anyMatch(roles::contains) || roles.contains("Admin");
    }



    
    @PostMapping("/apply")
    public ResponseEntity<?> applyForJob(@RequestHeader("Authorization") String token,
                                         @RequestBody @Valid ApplicationDTO requestDTO) {
        // 🔐 Validate token and extract user info
        UserDTO user = validateToken(token);

        if (!isAuthorized(user, "JobSeeker")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        // 🔍 Resolve jobSeekerId via Feign
        ResponseEntity<JobSeekerDTO> profileResponse = userFeignClient.getJobSeekerByEmail(user.getUserName(), token);
        JobSeekerDTO profile = profileResponse.getBody();

        if (profile == null || profile.getJobSeekerId() == null) {
            logger.error("Failed to resolve jobSeekerId for email {}", user.getUserName());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Unable to resolve jobSeekerId from email");
        }

        // 🛠️ Build secure ApplicationDTO
        ApplicationDTO applicationDTO = new ApplicationDTO();
        applicationDTO.setJobId(requestDTO.getJobId());
        applicationDTO.setEmployerId(requestDTO.getEmployerId());      
        applicationDTO.setJobSeekerEmail(user.getUserName());
     applicationDTO.setJobSeekerId(profile.getJobSeekerId());
   // ✅ Injected by backend
        applicationDTO.setAppliedDate(LocalDate.now());      // ✅ Injected by backend
        applicationDTO.setStatus(ApplicationStatus.APPLIED); // ✅ Inject default status
        logger.info("JobSeeker {} (ID: {}) applying for job ID {}", user.getUserName(), profile.getJobSeekerId(), requestDTO.getJobId());

        try {
            ApplicationDTO savedApplication = applicationService.applyForJob(applicationDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedApplication);
        } catch (Exception e) {
            logger.error("Error applying for job", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error applying for job");
        }
    }
    // 📄 Get applications by JobSeeker ID
    @GetMapping("/seeker/{jobSeekerId}")
    public ResponseEntity<?> getApplicationsBySeeker(@RequestHeader("Authorization") String token,
                                                     @PathVariable Long jobSeekerId) {
        UserDTO user = validateToken(token);
        if (!isAuthorized(user, "JobSeeker", "Admin")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        try {
            List<ApplicationDTO> applications = applicationService.getApplicationsBySeeker(jobSeekerId);
            return ResponseEntity.ok(applications);
        } catch (Exception e) {
            logger.error("Error fetching applications for JobSeeker", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error fetching applications");
        }
    }

    // 🔍 Get a single application by ID
    @GetMapping("/{applicationId}")
    public ResponseEntity<?> getApplication(@RequestHeader("Authorization") String token,
                                            @PathVariable Long applicationId) {
        UserDTO user = validateToken(token);
        if (!isAuthorized(user, "JobSeeker", "Employer", "Admin")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        try {
            Application application = applicationService.getApplication(applicationId);
            ApplicationDTO dto = ApplicationMapper.toDTO(application);
            return ResponseEntity.ok(dto);
        } catch (ApplicationNotFoundException e) {
            logger.error("Application not found", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Application not found");
        }
    }

    
    @GetMapping
    public ResponseEntity<?> getAllApplications(@RequestHeader("Authorization") String token) {
        UserDTO user = validateToken(token);
        if (!isAuthorized(user, "Employer")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        try {
            List<Application> applications = applicationService.getAllApplications();
            List<ApplicationDTO> dtos = applications.stream().map(ApplicationMapper::toDTO).toList();
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            logger.error("Error fetching all applications", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error fetching applications");
        }
    }

    // 🔗 Feign: Get Job Details
    @GetMapping("/external/job/{jobId}")
    public ResponseEntity<?> fetchJobFromJobService(@RequestHeader("Authorization") String token,
                                                    @PathVariable Long jobId) {
        validateToken(token); // Optional: restrict to JobSeeker or Employer

        try {
            JobDTO job = jobFeignClient.getJobById(jobId,token);
            System.out.println(job);
            return ResponseEntity.ok(job);
            
        } catch (Exception e) {
            logger.error("Error fetching job details", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Job not found");
        }
    }

     
    
    @PostMapping("/apply/all")
    public ResponseEntity<?> applyToAllJobs(@RequestHeader("Authorization") String token) {
        UserDTO user = validateToken(token);
        if (!isAuthorized(user, "JobSeeker")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        Long jobSeekerId = user.getUserId();
        String jobSeekerEmail = user.getUserName();

        logger.info("JobSeeker {} applying to all jobs", jobSeekerEmail);

        try {
            List<JobDTO> jobs = jobFeignClient.getJobsFromBasket(jobSeekerId);
            if (jobs == null || jobs.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NO_CONTENT).body("No jobs available to apply");
            }

            List<ApplicationDTO> applied = new ArrayList<>();
            for (JobDTO job : jobs) {
                ApplicationDTO dto = new ApplicationDTO();
                dto.setJobId(job.getJobId());
                dto.setJobSeekerId(jobSeekerId);
                dto.setEmployerId(job.getEmployerId());
                dto.setJobSeekerEmail(jobSeekerEmail);
                dto.setAppliedDate(LocalDate.now());      

                ApplicationDTO saved = applicationService.applyForJob(dto);
                applied.add(saved);
            }

            logger.info("Applied to {} jobs", applied.size());
            return ResponseEntity.status(HttpStatus.CREATED).body(applied);
        } catch (Exception e) {
            logger.error("Error applying to all jobs", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to apply to all jobs");
        }
        
    }
    
 
    @PutMapping("/{applicationId}/status")
    public ResponseEntity<?> updateApplicationStatus(@RequestHeader("Authorization") String token,
                                                     @PathVariable Long applicationId,
                                                     @RequestBody Map<String, String> payload) {
        UserDTO user = validateToken(token);
        if (!isAuthorized(user, "Employer")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        String statusStr = payload.get("status");
        if (statusStr == null) {
            return ResponseEntity.badRequest().body("Missing status field");
        }

        try {
            ApplicationStatus newStatus = ApplicationStatus.valueOf(statusStr.toUpperCase());
            Application updated = applicationService.updateApplicationStatus(applicationId, newStatus);
            ApplicationDTO dto = ApplicationMapper.toDTO(updated);
            return ResponseEntity.ok(dto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid status value");
        } catch (ApplicationNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Application not found");
        } catch (Exception e) {
            logger.error("Error updating application status", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to update status");
        }
    }
    
    
    @GetMapping("/job/{jobId}")
    public ResponseEntity<?> getApplicationsByJob(@RequestHeader("Authorization") String token,
                                                  @PathVariable Long jobId) {
        UserDTO user = validateToken(token);
        if (!isAuthorized(user, "Employer", "Admin")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        try {
            List<ApplicationDTO> applications = applicationService.getApplicationsByJob(jobId);
            return ResponseEntity.ok(applications);
        } catch (Exception e) {
            logger.error("Error fetching applications for job ID {}", jobId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error fetching applications");
        }
    }
}