package com.jobapplication;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import com.jobapplication.client.JobFeignClient;
import com.jobapplication.client.JwtValidationClient;
import com.jobapplication.client.UserFeignClient;
import com.jobapplication.controller.JobBasketController;
import com.jobapplication.dto.JobDTO;
import com.jobapplication.dto.JobSeekerDTO;
import com.jobapplication.dto.UserDTO;
import com.jobapplication.exception.ApplicationNotFoundException;
import com.jobapplication.service.JobBasketService;

@WebMvcTest(JobBasketController.class)
@ExtendWith(SpringExtension.class)
class JobBasketControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private JobFeignClient jobFeignClient;
    @MockBean private UserFeignClient userFeignClient;
    @MockBean private JwtValidationClient jwtValidationClient;
    @MockBean private JobBasketService jobBasketService;

    private UserDTO jobSeekerUser;
    private JobSeekerDTO jobSeekerProfile;
    private JobDTO jobDTO;

    @BeforeEach
    void setup() {
        jobSeekerUser = new UserDTO();
        jobSeekerUser.setUserName("shruti@example.com");
        jobSeekerUser.setRoles(Set.of("JobSeeker"));
        jobSeekerUser.setUserId(100L);

        jobSeekerProfile = new JobSeekerDTO();
        jobSeekerProfile.setJobSeekerId(200L);

        jobDTO = new JobDTO(
            1L, "Java Dev", "Mumbai", "Backend role", "3+ years",
            12.0, "30 days", "Full-time", 300L, "TechCorp"
        );
    }

    // 🧪 Test: View basket with jobs
    @Test
    void viewJobsFromBasket_shouldReturnJobs_whenBasketNotEmpty() throws Exception {
        when(jwtValidationClient.validateToken(anyString()))
            .thenReturn(ResponseEntity.ok(jobSeekerUser));
        when(userFeignClient.getJobSeekerByEmail(eq("shruti@example.com"), anyString()))
            .thenReturn(ResponseEntity.ok(jobSeekerProfile));
        when(jobBasketService.viewJobBasket(eq(200L), anyString()))
            .thenReturn(List.of(jobDTO));

        mockMvc.perform(get("/jobbasket/view")
                .header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].jobId").value(1));
    }

    // 🧪 Test: View basket when empty
    @Test
    void viewJobsFromBasket_shouldReturnNoContent_whenBasketEmpty() throws Exception {
        when(jwtValidationClient.validateToken(anyString()))
            .thenReturn(ResponseEntity.ok(jobSeekerUser));
        when(userFeignClient.getJobSeekerByEmail(eq("shruti@example.com"), anyString()))
            .thenReturn(ResponseEntity.ok(jobSeekerProfile));
        when(jobBasketService.viewJobBasket(eq(200L), anyString()))
            .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/jobbasket/view")
                .header("Authorization", "Bearer token"))
                .andExpect(status().isNoContent())
                .andExpect(content().string("Basket is empty"));
    }

    // 🧪 Test: Add job to basket
    @Test
    void addJobToBasket_shouldReturnOk_whenJobAdded() throws Exception {
        when(jwtValidationClient.validateToken(anyString()))
            .thenReturn(ResponseEntity.ok(jobSeekerUser));
        when(userFeignClient.getJobSeekerByEmail(eq("shruti@example.com"), anyString()))
            .thenReturn(ResponseEntity.ok(jobSeekerProfile));

        mockMvc.perform(post("/jobbasket/add/1")
                .header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(content().string("Job added to basket"));
    }

    // 🧪 Test: Remove job from basket
    @Test
    void removeJobFromBasket_shouldReturnOk_whenRemoved() throws Exception {
        when(jwtValidationClient.validateToken(anyString()))
            .thenReturn(ResponseEntity.ok(jobSeekerUser));

        mockMvc.perform(delete("/jobbasket/remove/10")
                .header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(content().string("Job removed from basket"));
    }

    // 🧪 Test: Remove job from basket - not found
    @Test
    void removeJobFromBasket_shouldReturnNotFound_whenBasketItemMissing() throws Exception {
        when(jwtValidationClient.validateToken(anyString()))
            .thenReturn(ResponseEntity.ok(jobSeekerUser));
        doThrow(new ApplicationNotFoundException("Not found"))
            .when(jobBasketService).removeJobFromBasket(10L);

        mockMvc.perform(delete("/jobbasket/remove/10")
                .header("Authorization", "Bearer token"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Basket item not found"));
    }

    // 🧪 Test: Get JobSeeker profile
    @Test
    void getJobSeekerProfile_shouldReturnProfile_whenFound() throws Exception {
        when(jwtValidationClient.validateToken(anyString()))
            .thenReturn(ResponseEntity.ok(jobSeekerUser));
        when(userFeignClient.getJobSeeker(eq(100L), anyString()))
            .thenReturn(ResponseEntity.ok(jobSeekerProfile));

        mockMvc.perform(get("/jobbasket/profile/jobseeker")
                .header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobSeekerId").value(200));
    }

    // 🧪 Test: Get JobSeeker profile - not found
    @Test
    void getJobSeekerProfile_shouldReturnNotFound_whenMissing() throws Exception {
        when(jwtValidationClient.validateToken(anyString()))
            .thenReturn(ResponseEntity.ok(jobSeekerUser));
        when(userFeignClient.getJobSeeker(eq(100L), anyString()))
            .thenReturn(ResponseEntity.ok(null));

        mockMvc.perform(get("/jobbasket/profile/jobseeker")
                .header("Authorization", "Bearer token"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("JobSeeker not found"));
    }
}