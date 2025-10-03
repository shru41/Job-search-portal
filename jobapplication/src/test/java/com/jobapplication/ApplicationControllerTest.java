package com.jobapplication;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jobapplication.client.JobFeignClient;
import com.jobapplication.client.JwtValidationClient;
import com.jobapplication.client.MessageFeignClient;
import com.jobapplication.client.UserFeignClient;
import com.jobapplication.controller.ApplicationController;
import com.jobapplication.dto.ApplicationDTO;
import com.jobapplication.dto.JobDTO;
import com.jobapplication.dto.JobSeekerDTO;
import com.jobapplication.dto.UserDTO;
import com.jobapplication.entity.Application;
import com.jobapplication.entity.ApplicationStatus;
import com.jobapplication.service.ApplicationService;

@WebMvcTest(ApplicationController.class)
@ExtendWith(SpringExtension.class)
class ApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ApplicationService applicationService;

    @MockBean
    private JobFeignClient jobFeignClient;

    @MockBean
    private UserFeignClient userFeignClient;

    @MockBean
    private MessageFeignClient messageFeignClient;

    @MockBean
    private JwtValidationClient jwtValidationClient;

    private UserDTO jobSeekerUser;
    private JobSeekerDTO jobSeekerProfile;
    private ApplicationDTO applicationDTO;

    @BeforeEach
    void setup() {
        jobSeekerUser = new UserDTO();
        jobSeekerUser.setUserName("shruti@example.com");
        jobSeekerUser.setRoles(Set.of("JobSeeker"));
        jobSeekerUser.setUserId(100L);

        jobSeekerProfile = new JobSeekerDTO();
        jobSeekerProfile.setJobSeekerId(200L);

        applicationDTO = new ApplicationDTO();
        applicationDTO.setJobId(1L);
        applicationDTO.setEmployerId(300L);
        applicationDTO.setJobSeekerId(200L);
        applicationDTO.setJobSeekerEmail("shruti@example.com");
        applicationDTO.setAppliedDate(LocalDate.now());
        applicationDTO.setStatus(ApplicationStatus.APPLIED);
    }

    @Test
    void applyForJob_shouldReturnCreated_whenValidJobSeeker() throws Exception {
        when(jwtValidationClient.validateToken(anyString()))
            .thenReturn(ResponseEntity.ok(jobSeekerUser));
        when(userFeignClient.getJobSeekerByEmail(eq("shruti@example.com"), anyString()))
            .thenReturn(ResponseEntity.ok(jobSeekerProfile));
        when(applicationService.applyForJob(any(ApplicationDTO.class)))
            .thenReturn(applicationDTO);

        ApplicationDTO requestDTO = new ApplicationDTO();
        requestDTO.setJobId(1L);
        requestDTO.setEmployerId(300L);

        mockMvc.perform(post("/applications/apply")
                .header("Authorization", "Bearer token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(requestDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.jobId").value(1));
    }

    @Test
    void getApplicationsBySeeker_shouldReturnList_whenAuthorized() throws Exception {
        when(jwtValidationClient.validateToken(anyString()))
            .thenReturn(ResponseEntity.ok(jobSeekerUser));
        when(applicationService.getApplicationsBySeeker(200L))
            .thenReturn(List.of(applicationDTO));

        mockMvc.perform(get("/applications/seeker/200")
                .header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].jobId").value(1));
    }

    @Test
    void getApplication_shouldReturnApplication_whenFound() throws Exception {
        when(jwtValidationClient.validateToken(anyString()))
            .thenReturn(ResponseEntity.ok(jobSeekerUser));
        when(applicationService.getApplication(1L))
            .thenReturn(new Application()); // You can mock ApplicationMapper.toDTO separately

        mockMvc.perform(get("/applications/1")
                .header("Authorization", "Bearer token"))
                .andExpect(status().isOk());
    }

    @Test
    void getAllApplications_shouldReturnList_whenEmployer() throws Exception {
        UserDTO employerUser = new UserDTO();
        employerUser.setRoles(Set.of("Employer"));
        employerUser.setUserName("employer@example.com"); // Optional but safe

        Application mockApp = new Application();
        mockApp.setApplicationId(1L);
        mockApp.setJobId(101L);
        mockApp.setJobSeekerId(202L);
        mockApp.setEmployerId(303L);
        mockApp.setStatus(ApplicationStatus.APPLIED);
        mockApp.setAppliedDate(LocalDate.now());

        when(jwtValidationClient.validateToken(anyString()))
            .thenReturn(ResponseEntity.ok(employerUser));
        when(applicationService.getAllApplications())
            .thenReturn(List.of(mockApp));

        mockMvc.perform(get("/applications")
                .header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].applicationId").value(1));
    }

    @Test
    void fetchJobFromJobService_shouldReturnJob_whenFound() throws Exception {
        when(jwtValidationClient.validateToken(anyString()))
            .thenReturn(ResponseEntity.ok(jobSeekerUser));
        when(jobFeignClient.getJobById(eq(1L), anyString()))
            .thenReturn(new JobDTO(
            	    1L, "Java Dev", "Mumbai", "Backend role", "3+ years",
            	    12.0, "30 days", "Full-time", 300L, "TechCorp"));

        mockMvc.perform(get("/applications/external/job/1")
                .header("Authorization", "Bearer token"))
                .andExpect(status().isOk());
    }

    @Test
    void applyToAllJobs_shouldReturnCreated_whenJobsExist() throws Exception {
        when(jwtValidationClient.validateToken(anyString()))
            .thenReturn(ResponseEntity.ok(jobSeekerUser));
        when(jobFeignClient.getJobsFromBasket(100L))
            .thenReturn(List.of(new JobDTO(
            	    1L, "Java Dev", "Mumbai", "Backend role", "3+ years",
            	    12.0, "30 days", "Full-time", 300L, "TechCorp"
            	)));
        when(applicationService.applyForJob(any(ApplicationDTO.class)))
            .thenReturn(applicationDTO);

        mockMvc.perform(post("/applications/apply/all")
                .header("Authorization", "Bearer token"))
                .andExpect(status().isCreated());
    }

    @Test
    void updateApplicationStatus_shouldReturnOk_whenValidStatus() throws Exception {
        UserDTO employerUser = new UserDTO();
        employerUser.setRoles(Set.of("Employer"));
        employerUser.setUserName("employer@example.com");

        Application updatedApp = new Application();
        updatedApp.setApplicationId(1L);
        updatedApp.setStatus(ApplicationStatus.APPLIED);
        updatedApp.setJobId(101L);
        updatedApp.setJobSeekerId(202L);
        updatedApp.setEmployerId(303L);
        updatedApp.setAppliedDate(LocalDate.now());

        when(jwtValidationClient.validateToken(anyString()))
            .thenReturn(ResponseEntity.ok(employerUser));
        when(applicationService.updateApplicationStatus(eq(1L), eq(ApplicationStatus.APPLIED)))
            .thenReturn(updatedApp);

        mockMvc.perform(put("/applications/1/status")
                .header("Authorization", "Bearer token")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"APPLIED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicationId").value(1))
                .andExpect(jsonPath("$.status").value("APPLIED"));
    }}