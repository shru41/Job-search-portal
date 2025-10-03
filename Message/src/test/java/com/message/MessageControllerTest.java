package com.message;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.message.client.JwtValidationClient;
import com.message.client.UserFeignClient;
import com.message.controller.MessageController;
import com.message.dto.EmployerDTO;
import com.message.dto.JobSeekerDTO;
import com.message.dto.UserDTO;
import com.message.entity.Message;
import com.message.service.MessageService;

@WebMvcTest(MessageController.class)
@ExtendWith(SpringExtension.class)
class MessageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean private MessageService messageService;
    @MockBean private JwtValidationClient jwtValidationClient;
    @MockBean private UserFeignClient userFeignClient;

    private UserDTO jobSeekerUser;
    private UserDTO employerUser;
    private EmployerDTO employerDTO;
    private JobSeekerDTO jobSeekerDTO;
    private Message message;

    @BeforeEach
    void setup() {
        jobSeekerUser = new UserDTO();
        jobSeekerUser.setUserName("shruti@example.com");
        jobSeekerUser.setRoles(Set.of("JobSeeker"));

        employerUser = new UserDTO();
        employerUser.setUserName("employer@example.com");
        employerUser.setRoles(Set.of("Employer"));

        employerDTO = new EmployerDTO();
        employerDTO.setEmail("employer@example.com");

        jobSeekerDTO = new JobSeekerDTO();
        jobSeekerDTO.setEmail("shruti@example.com");

        message = new Message();
        message.setMessageId(1L);
        message.setSenderEmail("shruti@example.com");
        message.setReceiverEmail("employer@example.com");
       message.setDescription("Hi");
    }

    // 🧪 JobSeeker sends message
    @Test
    void sendMessageAsJobSeeker_shouldReturnCreated() throws Exception {
        when(jwtValidationClient.validateToken(anyString()))
            .thenReturn(ResponseEntity.ok(jobSeekerUser));
        when(userFeignClient.getEmployerPublic(101L))
            .thenReturn(ResponseEntity.ok(employerDTO));
        when(messageService.sendMessage(any(Message.class), anyString(), eq(jobSeekerUser)))
            .thenReturn(message);

        Message payload = new Message();
        payload.setEmployerId(101L);
        payload.setDescription("Hello!");

        mockMvc.perform(post("/messages/jobseeker")
                .header("Authorization", "Bearer token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.messageId").value(1));
    }

    // 🧪 Employer sends message
    @Test
    void sendMessageAsEmployer_shouldReturnCreated() throws Exception {
        when(jwtValidationClient.validateToken(anyString()))
            .thenReturn(ResponseEntity.ok(employerUser));
        when(userFeignClient.getJobSeekerPublic(202L))
            .thenReturn(ResponseEntity.ok(jobSeekerDTO));
        when(messageService.sendMessage(any(Message.class), anyString(), eq(employerUser)))
            .thenReturn(message);

        Message payload = new Message();
        payload.setJobSeekerId(202L);
        payload.setDescription("Hi there!");

        mockMvc.perform(post("/messages/employer")
                .header("Authorization", "Bearer token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.messageId").value(1));
    }

    // 🧪 Get messages for JobSeeker
    @Test
    void getMessagesForJobSeeker_shouldReturnMessages() throws Exception {
        when(jwtValidationClient.validateToken(anyString()))
            .thenReturn(ResponseEntity.ok(jobSeekerUser));
        when(messageService.getMessagesByJobSeeker(200L))
            .thenReturn(List.of(message));

        mockMvc.perform(get("/messages/seeker/200")
                .header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].messageId").value(1));
    }

    // 🧪 Get messages for Employer
    @Test
    void getMessagesForEmployer_shouldReturnMessages() throws Exception {
        when(jwtValidationClient.validateToken(anyString()))
            .thenReturn(ResponseEntity.ok(employerUser));
        when(messageService.getMessagesByEmployer(300L))
            .thenReturn(List.of(message));

        mockMvc.perform(get("/messages/employer/300")
                .header("Authorization", "Bearer token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].messageId").value(1));
    }

    // 🧪 Unauthorized role
    @Test
    void sendMessageAsJobSeeker_shouldReturnForbidden_whenRoleInvalid() throws Exception {
        UserDTO invalidUser = new UserDTO();
        invalidUser.setUserName("someone@example.com");
        invalidUser.setRoles(Set.of("Employer")); // Not JobSeeker

        when(jwtValidationClient.validateToken(anyString()))
            .thenReturn(ResponseEntity.ok(invalidUser));

        Message payload = new Message();
        payload.setEmployerId(101L);
        payload.setDescription("Hello!");

        mockMvc.perform(post("/messages/jobseeker")
                .header("Authorization", "Bearer token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(payload)))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Access denied"));
    }
}