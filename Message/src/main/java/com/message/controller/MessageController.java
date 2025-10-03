package com.message.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.message.client.JwtValidationClient;
import com.message.client.UserFeignClient;
import com.message.dto.EmployerDTO;
import com.message.dto.JobSeekerDTO;
import com.message.dto.UserDTO;
import com.message.entity.Message;
import com.message.service.MessageService;


@RestController
@RequestMapping("/messages")
@CrossOrigin
public class MessageController {

    private static final Logger logger = LoggerFactory.getLogger(MessageController.class);

    @Autowired
    private MessageService messageService;

    @Autowired
    private JwtValidationClient jwtValidationClient;

    @Autowired
    private UserFeignClient userFeignClient;

    private UserDTO validateToken(String token) {
        ResponseEntity<UserDTO> response = jwtValidationClient.validateToken(token);
        UserDTO user = response.getBody();

        if (user == null || user.getUserName() == null || user.getRoles() == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid or expired token");
        }

        return user;
    }

    private boolean isAuthorized(UserDTO user, String... allowedRoles) {
        Set<String> roles = user.getRoles();
        return Arrays.stream(allowedRoles).anyMatch(roles::contains) || roles.contains("Admin");
    }

   

    @PostMapping("/jobseeker")
    public ResponseEntity<?> sendMessageAsJobSeeker(@RequestHeader("Authorization") String token,
                                                    @RequestBody Message messagePayload) {
        UserDTO user = validateToken(token);

        if (!isAuthorized(user, "JobSeeker")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        try {
            logger.info("JobSeeker sending message: {}", user.getUserName());

            // ✅ Fetch jobSeekerId using email
            ResponseEntity<JobSeekerDTO> response = userFeignClient.getJobSeekerByEmail(token, user.getUserName());
            JobSeekerDTO jobSeeker = response.getBody();

            if (jobSeeker == null || jobSeeker.getJobSeekerId() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("JobSeeker not found");
            }

            messagePayload.setJobSeekerId(jobSeeker.getJobSeekerId()); 
            messagePayload.setSenderEmail(user.getUserName());
            messagePayload.setReceiverEmail(fetchEmployerEmailPublic(messagePayload.getEmployerId()));

            Message savedMessage = messageService.sendMessage(messagePayload, token, user);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedMessage);
        } catch (Exception e) {
            logger.error("Error sending message as JobSeeker", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error sending message: " + e.getMessage());
        }
    }
//    @PostMapping("/employer")
//    public ResponseEntity<?> sendMessageAsEmployer(@RequestHeader("Authorization") String token,
//                                                   @RequestBody Message messagePayload) {
//        UserDTO user = validateToken(token);
//
//        if (!isAuthorized(user, "Employer")) {
//            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
//        }
//
//        try {
//            logger.info("Employer sending message: {}", user.getUserName());
//            messagePayload.setSenderEmail(user.getUserName());
//            messagePayload.setReceiverEmail(fetchJobSeekerEmailPublic(messagePayload.getJobSeekerId()));
//            Message savedMessage = messageService.sendMessage(messagePayload, token, user);
//            return ResponseEntity.status(HttpStatus.CREATED).body(savedMessage);
//        } catch (Exception e) {
//            logger.error("Error sending message as Employer", e);
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error sending message: " + e.getMessage());
//        }
//    }
    
    @PostMapping("/employer")
    public ResponseEntity<?> sendMessageAsEmployer(@RequestHeader("Authorization") String token,
                                                   @RequestBody Message messagePayload) {
        UserDTO user = validateToken(token);

        if (!isAuthorized(user, "Employer")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        try {
            logger.info("Employer sending message: {}", user.getUserName());

            // ✅ Inject sender identity
            messagePayload.setSenderEmail(user.getUserName());

            // ✅ Inject receiver identity
            messagePayload.setReceiverEmail(fetchJobSeekerEmailPublic(messagePayload.getJobSeekerId()));

            // ✅ Inject employerId from backend
            Long employerId = fetchEmployerIdByEmail(user.getUserName());
            messagePayload.setEmployerId(employerId);

            Message savedMessage = messageService.sendMessage(messagePayload, token, user);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedMessage);
        } catch (Exception e) {
            logger.error("Error sending message as Employer", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error sending message: " + e.getMessage());
        }
    }

    private Long fetchEmployerIdByEmail(String userName) {
	// TODO Auto-generated method stub
	return null;
}

	@GetMapping("/seeker/{jobSeekerId}")
    public ResponseEntity<?> getMessagesForJobSeeker(@RequestHeader("Authorization") String token,
                                                     @PathVariable Long jobSeekerId) {
        UserDTO user = validateToken(token);

        if (!isAuthorized(user, "JobSeeker", "Admin")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        try {
            logger.info("Fetching messages for JobSeeker ID: {}", jobSeekerId);
            List<Message> messages = messageService.getMessagesByJobSeeker(jobSeekerId);
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            logger.error("Error fetching messages for JobSeeker", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error fetching messages");
        }
    }

    @GetMapping("/employer/{employerId}")
    public ResponseEntity<?> getMessagesForEmployer(@RequestHeader("Authorization") String token,
                                                    @PathVariable Long employerId) {
        UserDTO user = validateToken(token);

        if (!isAuthorized(user, "Employer", "Admin")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied");
        }

        try {
            logger.info("Fetching messages for Employer ID: {}", employerId);
            List<Message> messages = messageService.getMessagesByEmployer(employerId);
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            logger.error("Error fetching messages for Employer", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error fetching messages");
        }
    }

    // ✅ Use public endpoints 
    private String fetchEmployerEmailPublic(Long employerId) {
        ResponseEntity<EmployerDTO> response = userFeignClient.getEmployerPublic(employerId);
        EmployerDTO employer = response.getBody();
        if (employer == null || employer.getEmail() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employer email not found");
        }
        return employer.getEmail();
    }

    private String fetchJobSeekerEmailPublic(Long jobSeekerId) {
        ResponseEntity<JobSeekerDTO> response = userFeignClient.getJobSeekerPublic(jobSeekerId);
        JobSeekerDTO seeker = response.getBody();
        if (seeker == null || seeker.getEmail() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "JobSeeker email not found");
        }
        return seeker.getEmail();
    }
    
   
}