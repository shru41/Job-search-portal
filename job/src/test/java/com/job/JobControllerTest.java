package com.job;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.job.client.JwtValidationClient;
import com.job.client.UserClient;
import com.job.controller.JobController;
import com.job.dto.EmployerDTO;
import com.job.dto.JobDTO;
import com.job.dto.UserDTO;
import com.job.entity.Job;
import com.job.service.JobService;

@ExtendWith(SpringExtension.class)
@WebMvcTest(JobController.class)
class JobControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JobService jobService;

    @MockBean
    private JwtValidationClient jwtValidationClient;

    @MockBean
    private UserClient userClient;

    private UserDTO mockUser;
    private EmployerDTO mockEmployer;
    private Job mockJob;

    @BeforeEach
    void setup() {
        mockUser = new UserDTO();
        mockUser.setUserName("shruti");
        mockUser.setRoles(Set.of("Employer"));

        mockEmployer = new EmployerDTO();
        mockEmployer.setEmployerId(101L);
        mockEmployer.setCompanyName("TechCorp");

        mockJob = new Job();
        mockJob.setJobId(1L);
        mockJob.setTitle("Java Developer");
        mockJob.setEmployerId(101L);
    }

    @Test
    void postJob_shouldReturnCreated_whenValidEmployer() throws Exception {
        JobDTO jobDTO = new JobDTO();
        jobDTO.setTitle("Java Developer");

        when(jwtValidationClient.validateToken(anyString())).thenReturn(mockUser);
        when(userClient.getEmployerByUsername("shruti")).thenReturn(mockEmployer);
        when(jobService.postJob(any(Job.class), eq(mockUser))).thenReturn(mockJob);

        mockMvc.perform(post("/jobs")
                .header("Authorization", "Bearer token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(jobDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Java Developer"));
    }

    @Test
    void getJobById_shouldReturnJob_whenFound() throws Exception {
        when(jwtValidationClient.validateToken(anyString())).thenReturn(mockUser);
        when(jobService.getJobById(1L)).thenReturn(mockJob);

        mockMvc.perform(get("/jobs/1")
                .header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobId").value(1));
    }

    @Test
    void getAllJobs_shouldReturnList() throws Exception {
        when(jwtValidationClient.validateToken(anyString())).thenReturn(mockUser);
        when(jobService.getAllJobs()).thenReturn(List.of(mockJob));

        mockMvc.perform(get("/jobs/all")
                .header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].jobId").value(1));
    }

    @Test
    void deleteJob_shouldReturnOk_whenAuthorized() throws Exception {
        when(jwtValidationClient.validateToken(anyString())).thenReturn(mockUser);
        when(jobService.getJobById(1L)).thenReturn(mockJob);
        when(userClient.getEmployerByUsername("shruti")).thenReturn(mockEmployer);

        mockMvc.perform(delete("/jobs/1")
                .header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(content().string("Job deleted successfully"));
    }

    @Test
    void editJob_shouldReturnForbidden_whenNotOwner() throws Exception {
        mockUser.setRoles(Set.of("Employer"));
        mockEmployer.setEmployerId(999L); // mismatch

        when(jwtValidationClient.validateToken(anyString())).thenReturn(mockUser);
        when(jobService.getJobById(1L)).thenReturn(mockJob);
        when(userClient.getEmployerByUsername("shruti")).thenReturn(mockEmployer);

        JobDTO jobDTO = new JobDTO();
        jobDTO.setTitle("Updated Title");

        mockMvc.perform(put("/jobs/1")
                .header("Authorization", "Bearer token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(jobDTO)))
                .andExpect(status().isForbidden())
                .andExpect(content().string("You can only edit your own jobs"));
    }
}