package com.users;

import com.users.controller.UserController;
import com.users.dto.EmployerDTO;
import com.users.dto.JobSeekerDTO;
import com.users.dto.UserDTO;
import com.users.entity.Employer;
import com.users.entity.JobSeeker;
import com.users.service.UserService;
import com.users.client.JwtValidationClient;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
public class UserControllerTest {

    @InjectMocks
    private UserController userController;

    @Mock
    private UserService userService;

    @Mock
    private JwtValidationClient jwtValidationClient;

    private UserDTO mockUser;

    @BeforeEach
    void setup() {
        mockUser = new UserDTO();
        mockUser.setUserName("test@example.com");
        mockUser.setUserFirstName("Test");
        mockUser.setUserLastName("User");
        mockUser.setRoles(Set.of("JobSeeker"));

        when(jwtValidationClient.validateToken(anyString())).thenReturn(ResponseEntity.ok(mockUser));

    }

    @Test
    void testCreateJobSeekerProfile_Success() {
        Map<String, Object> payload = Map.of("key", "value");

        JobSeeker jobSeeker = new JobSeeker(payload);
        jobSeeker.setEmail("test@example.com");
        jobSeeker.setName("Test User");

        when(userService.saveJobSeeker(any(JobSeeker.class))).thenReturn(jobSeeker);

        ResponseEntity<?> response = userController.createProfile("Bearer token", payload);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(userService).saveJobSeeker(any(JobSeeker.class));
    }

    @Test
    void testCreateEmployerProfile_Success() {
        mockUser.setRoles(Set.of("Employer"));
        Map<String, Object> payload = Map.of("key", "value");

        Employer employer = new Employer(payload);
        employer.setEmail("test@example.com");
        employer.setName("Test User");

        when(userService.saveEmployer(any(Employer.class))).thenReturn(employer);

        ResponseEntity<?> response = userController.createProfile("Bearer token", payload);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        verify(userService).saveEmployer(any(Employer.class));
    }

    @Test
    void testCreateProfile_UnsupportedRole() {
        mockUser.setRoles(Set.of("Admin"));
        Map<String, Object> payload = Map.of("key", "value");

        ResponseEntity<?> response = userController.createProfile("Bearer token", payload);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals("Unsupported role for profile creation", response.getBody());
    }

    @Test
    void testGetJobSeekerProfile_Success() {
        JobSeeker seeker = new JobSeeker();
        seeker.setJobSeekerId(1L);

        when(userService.getJobSeekerById(1L)).thenReturn(seeker);

        ResponseEntity<?> response = userController.getJobSeekerProfile("Bearer token", 1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userService).getJobSeekerById(1L);
    }

    @Test
    void testGetJobSeekerProfile_NotFound() {
        when(userService.getJobSeekerById(1L)).thenThrow(new RuntimeException("Not found"));

        ResponseEntity<?> response = userController.getJobSeekerProfile("Bearer token", 1L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("JobSeeker profile not found", response.getBody());
    }
    
    

    
    

   

}
