package com.job.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.job.client.JwtValidationClient;
import com.job.client.UserClient;
import com.job.dto.EmployerDTO;
import com.job.dto.JobSeekerDTO;
import com.job.dto.JobDTO;
import com.job.dto.UserDTO;
import com.job.entity.Job;
import com.job.exception.JobNotFoundException;
import com.job.service.JobService;
import com.job.util.JobMapper;

import feign.FeignException;

@RestController
@RequestMapping("/jobs")
@CrossOrigin
public class JobController {

    private static final Logger logger = LoggerFactory.getLogger(JobController.class);

    @Autowired
    private JobService jobService;

    @Autowired
    private JwtValidationClient jwtValidationClient;

    @Autowired
    private UserClient userClient;

    // ✅ Token validation via JWT microservice
    private UserDTO validateToken(String token) {
        UserDTO user = jwtValidationClient.validateToken(token);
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


   /* @PostMapping
    public ResponseEntity<?> postJob(@RequestHeader("Authorization") String token,
                                     @RequestBody JobDTO jobDTO) {
        UserDTO user = validateToken(token); // Extracted from JWT

        if (!user.getRoles().contains("Employer")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        try {
            EmployerDTO employer = userClient.getEmployerByUsername(user.getUserName());

            jobDTO.setEmployerId(employer.getEmployerId());
            jobDTO.setCompanyName(employer.getCompanyName());

            Job job = jobService.createJob(jobDTO, user);
            JobDTO responseDTO = JobMapper.toDTO(job);
            return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
        } catch (FeignException.NotFound e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Employer not found");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error posting job");
        }
    }*/
    
    
    @PostMapping
    public ResponseEntity<?> postJob(@RequestHeader("Authorization") String token,
                                     @RequestBody JobDTO jobDTO) {
        try {
            UserDTO user = validateToken(token); // Extracted from JWT

            EmployerDTO employer = userClient.getEmployerByUsername(user.getUserName());

            // Inject employer details into jobDTO
            jobDTO.setEmployerId(employer.getEmployerId());
            jobDTO.setCompanyName(employer.getCompanyName());

            // Convert DTO to entity and post job
            Job job = jobService.postJob(JobMapper.toEntity(jobDTO), user);

            // Convert back to DTO for response
            JobDTO responseDTO = JobMapper.toDTO(job);

            return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);

        } catch (FeignException.NotFound e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Employer not found");
        } catch (Exception e) {
            logger.error("Error posting job", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error posting job");
        }
    }

    // ✅ GET /jobs/{id} — Fetch job by ID
    @GetMapping("/{jobId}")
    public ResponseEntity<?> getJobById(@RequestHeader("Authorization") String token,
                                        @PathVariable Long jobId) {
        validateToken(token); // Any authenticated user

        try {
            Job job = jobService.getJobById(jobId);
            return ResponseEntity.ok(job);
        } catch (JobNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Job not found");
        }
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllJobs(@RequestHeader("Authorization") String token) {
        UserDTO user = validateToken(token); // Any authenticated user

        try {
            List<Job> jobs = jobService.getAllJobs(); // Fetch from DB
            List<JobDTO> jobDTOs = jobs.stream()
                                       .map(JobMapper::toDTO)
                                       .toList(); // Convert to DTOs
            return ResponseEntity.ok(jobDTOs);
        } catch (Exception e) {
            logger.error("Error fetching jobs", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body("Error fetching jobs");
        }
    }
    
    
    
    // ✅ GET /jobs/employer — Fetch jobs for logged-in employer
    @GetMapping("/employer")
    public ResponseEntity<?> getJobsForEmployer(@RequestHeader("Authorization") String token) {
        UserDTO user = validateToken(token);

        if (!isAuthorized(user, "Employer")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        try {
            EmployerDTO employer = userClient.getEmployerByUsername(user.getUserName());
            List<Job> jobs = jobService.getJobsByEmployer(employer.getEmployerId());
            return ResponseEntity.ok(jobs);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error fetching jobs");
        }
    }

    // ✅ GET /jobs/search?keyword=java
    @GetMapping("/search")
    public ResponseEntity<?> searchJobs(@RequestHeader("Authorization") String token,
                                        @RequestParam String keyword) {
        validateToken(token); // Any authenticated user
        List<Job> jobs = jobService.searchJobs(keyword);
        return ResponseEntity.ok(jobs);
    }

    // ✅ GET /jobs/location?city=Mumbai
    @GetMapping("/location")
    public ResponseEntity<?> searchJobsByLocation(@RequestHeader("Authorization") String token,
                                                  @RequestParam String city) {
        validateToken(token); // Any authenticated user
        List<Job> jobs = jobService.searchJobsByLocation(city);
        return ResponseEntity.ok(jobs);
    }
    
    
    
    @PutMapping("/{jobId}")
    public ResponseEntity<?> editJob(@RequestHeader("Authorization") String token,
                                     @PathVariable Long jobId,
                                     @RequestBody JobDTO jobDTO) {
        UserDTO user = validateToken(token);

        if (!isAuthorized(user, "Employer", "Admin")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        try {
            Job existingJob = jobService.getJobById(jobId);
            EmployerDTO employer = userClient.getEmployerByUsername(user.getUserName());

            if (!existingJob.getEmployerId().equals(employer.getEmployerId()) && !user.getRoles().contains("Admin")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You can only edit your own jobs");
            }

            jobDTO.setCompanyName(employer.getCompanyName());
            jobDTO.setEmployerId(employer.getEmployerId()); // Optional if you added this field

            Job updatedJob = jobService.updateJob(jobId, jobDTO, user);
            JobDTO responseDTO = JobMapper.toDTO(updatedJob);
            return ResponseEntity.ok(responseDTO);
        } catch (JobNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Job not found");
        } catch (Exception e) {
            logger.error("Error updating job", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error updating job");
        }
    }
    
        
        @DeleteMapping("/{jobId}")
        public ResponseEntity<?> deleteJob(@RequestHeader("Authorization") String token,
                                           @PathVariable Long jobId) {
            UserDTO user = validateToken(token);

            if (!isAuthorized(user, "Employer", "Admin")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
            }

            try {
                Job job = jobService.getJobById(jobId);
                EmployerDTO employer = userClient.getEmployerByUsername(user.getUserName());

                if (!job.getEmployerId().equals(employer.getEmployerId()) && !user.getRoles().contains("Admin")) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You can only delete your own jobs");
                }

                jobService.deleteJob(jobId);
                return ResponseEntity.ok("Job deleted successfully");
            } catch (JobNotFoundException e) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Job not found");
            } catch (Exception e) {
                logger.error("Error deleting job", e);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error deleting job");
            }
        }
        }
        

