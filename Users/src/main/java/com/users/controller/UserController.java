

package com.users.controller;

import com.users.entity.JobSeeker;
import com.users.entity.Employer;
import com.users.entity.Role;
import com.users.dto.JobSeekerDTO;
import com.users.dto.EmployerDTO;
import com.users.dto.UserDTO;
import com.users.client.JwtValidationClient;
import com.users.repository.EmployerRepository;
import com.users.service.UserService;
import com.users.util.UserMapper;

import jakarta.persistence.EntityNotFoundException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RestController
@RequestMapping("/endusers")
@CrossOrigin
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private JwtValidationClient jwtValidationClient;

    @Autowired
    private EmployerRepository employerRepository;
    
    
  

    private UserDTO validateToken(String token) {
        UserDTO body = jwtValidationClient.validateToken(token).getBody();
        if (body == null || body.getUserName() == null || body.getRoles() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired token");
        }
        return body;
    }

    private boolean isAuthorized(UserDTO user, String... allowedRoles) {
        Set<String> roles = user.getRoles();
        return Arrays.stream(allowedRoles).anyMatch(roles::contains) || roles.contains("Admin");
    }

    @PostMapping("/profile")
    public ResponseEntity<?> createProfile(@RequestHeader("Authorization") String token,
                                           @RequestBody Map<String, Object> payload) {
        UserDTO user = validateToken(token);
        String username = user.getUserName();
        String fullName = Stream.of(user.getUserFirstName(), user.getUserLastName())
                .filter(Objects::nonNull)
                .collect(Collectors.joining(" "));
        Set<String> roles = user.getRoles();

        try {
            if (roles.contains("JobSeeker")) {
                JobSeeker jobSeeker = new JobSeeker(payload);
                jobSeeker.setEmail(username);
                jobSeeker.setName(fullName);

                JobSeeker saved = userService.saveJobSeeker(jobSeeker);
                return ResponseEntity.status(HttpStatus.CREATED).body(UserMapper.toDto(saved));
            } else if (roles.contains("Employer")) {
           

                Employer employer = new Employer(payload);
                employer.setEmail(username);
                employer.setName(fullName);

                Employer saved = userService.saveEmployer(employer);
                return ResponseEntity.status(HttpStatus.CREATED).body(UserMapper.toDto(saved));
            } else {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Unsupported role for profile creation");
            }
        } catch (Exception e) {
            log.error("Error creating profile", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error creating profile: " + e.getMessage());
        }
    }

    @GetMapping("/jobseeker/profile/{id}")
    public ResponseEntity<?> getJobSeekerProfile(@RequestHeader("Authorization") String token,
                                                 @PathVariable Long id) {
        UserDTO user = validateToken(token);
        if (!isAuthorized(user, "JobSeeker","Employer")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        try {
            JobSeeker seeker = userService.getJobSeekerById(id);
            return ResponseEntity.ok(UserMapper.toDto(seeker));
        } catch (Exception e) {
            log.error("Error fetching JobSeeker profile for ID {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("JobSeeker profile not found");
        }
    }

    @GetMapping("/employer/profile/{id}")
    public ResponseEntity<?> getEmployerProfile(@RequestHeader("Authorization") String token,
                                                @PathVariable Long id) {
        UserDTO user = validateToken(token);
        if (!isAuthorized(user, "Employer")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        try {
            Employer employer = userService.getEmployerById(id);
            return ResponseEntity.ok(UserMapper.toDto(employer));
        } catch (Exception e) {
            log.error("Error fetching Employer profile for ID {}: {}", id, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Employer profile not found");
        }
    }

    @GetMapping("/employer/{id}")
    public ResponseEntity<EmployerDTO> getEmployerPublic(@PathVariable Long id) {
        try {
            Employer employer = userService.getEmployerById(id);
            EmployerDTO dto = UserMapper.toDto(employer);
            return ResponseEntity.ok(dto);
        } catch (EntityNotFoundException e) {
            log.warn("Employer not found for ID: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        } catch (Exception e) {
            log.error("Error fetching employer by ID: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    @GetMapping("/jobseeker/{id}")
    public ResponseEntity<JobSeekerDTO> getJobSeekerPublic(@PathVariable Long id) {
        try {
            JobSeeker seeker = userService.getJobSeekerById(id);
            JobSeekerDTO dto = UserMapper.toDto(seeker);
            return ResponseEntity.ok(dto);
        } catch (EntityNotFoundException e) {
            log.warn("JobSeeker not found for ID: {}", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        } catch (Exception e) {
            log.error("Error fetching jobseeker by ID: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    @PutMapping("/jobseeker/profile")
    public ResponseEntity<?> updateJobSeekerProfile(@RequestHeader("Authorization") String token,
                                                    @RequestBody Map<String, Object> payload) {
        UserDTO user = validateToken(token);

        if (!user.getRoles().contains("JobSeeker")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        try {
            JobSeeker jobSeeker = new JobSeeker(payload);
            jobSeeker.setEmail(user.getUserName());
            String name = (user.getUserFirstName() + " " + user.getUserLastName()).trim();
            if (name.isBlank()) {
                name = user.getUserName(); // fallback to email
            }
            jobSeeker.setName(name);


            JobSeeker updated = userService.updateJobSeeker(user.getUserName(), jobSeeker);
            return ResponseEntity.ok(UserMapper.toDto(updated));
        } catch (Exception e) {
            log.error("Error updating JobSeeker profile for {}: {}", user.getUserName(), e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error updating JobSeeker profile");
        }
    }
    
    
    @PutMapping("/employer/profile")
    public ResponseEntity<?> updateEmployerProfile(@RequestHeader("Authorization") String token,
                                                   @RequestBody Map<String, Object> payload) {
        UserDTO user = validateToken(token);

        if (!user.getRoles().contains("Employer")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        try {
            Employer employer = new Employer(payload);
            employer.setEmail(user.getUserName());
            employer.setName(user.getUserFirstName() + " " + user.getUserLastName());


            Employer updated = userService.updateEmployerByUserName(user.getUserName(), employer);
            return ResponseEntity.ok(UserMapper.toDto(updated));
        } catch (Exception e) {
            log.error("Error updating Employer profile for {}: {}", user.getUserName(), e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error updating Employer profile");
        }
    }
    
   
    @DeleteMapping("/profile/{id}")
    public ResponseEntity<?> deleteProfile(@RequestHeader("Authorization") String token,
                                           @PathVariable Long id) {
        UserDTO user = validateToken(token);

        if (!isAuthorized(user, "Employer", "JobSeeker")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        try {
            userService.deleteProfileById(id); // Handles both JobSeeker and Employer internally
            return ResponseEntity.ok("Profile deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Profile not found");
        }
    }
    @GetMapping("/search")
    public ResponseEntity<?> searchJobSeekers(@RequestHeader("Authorization") String token,
                                              @RequestParam String skill) {
        UserDTO user = validateToken(token);
        if (!isAuthorized(user, "Employer")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        List<JobSeeker> seekers = userService.searchJobSeekersBySkill(skill);
        List<JobSeekerDTO> dtos = seekers.stream().map(UserMapper::toDto).toList();
        return ResponseEntity.ok(dtos);
    }
   
    @GetMapping("/jobseeker/email/{email}")
    public ResponseEntity<?> getJobSeekerByEmail(@RequestHeader("Authorization") String token,
                                                 @PathVariable String email) {
        UserDTO user = validateToken(token);
        if (!isAuthorized(user, "JobSeeker", "Employer", "Admin")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        try {
            JobSeeker seeker = userService.getJobSeekerByEmail(email);
            return ResponseEntity.ok(UserMapper.toDto(seeker));
        } catch (Exception e) {
            log.error("Error fetching JobSeeker by email: {}", email, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("JobSeeker not found");
        }
    }
    

    
    
    @GetMapping("/username/{username}")
    public ResponseEntity<EmployerDTO> getEmployerByUsername(@PathVariable String username) {
        try {
            Employer employer = userService.getEmployerByUsername(username);
            EmployerDTO dto = new EmployerDTO();
            dto.setEmployerId(employer.getEmployerId());
            dto.setEmail(employer.getEmail());
            dto.setAddress(employer.getAddress());
            dto.setCompanyName(employer.getCompanyName());

            return ResponseEntity.ok(dto);
        } catch (EntityNotFoundException e) {
            log.warn("Employer not found for username: {}", username);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new EmployerDTO()); // ✅ Return empty DTO
        } catch (Exception e) {
            log.error("Unexpected error while fetching employer by username: {}", username, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body(new EmployerDTO()); // ✅ Return empty DTO
        }
    }

}

   
  
