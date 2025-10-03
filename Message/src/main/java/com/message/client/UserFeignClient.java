package com.message.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import com.message.dto.EmployerDTO;
import com.message.dto.JobSeekerDTO;

@FeignClient(name = "Users")
public interface UserFeignClient {

    @GetMapping("/endusers/jobseeker/profile/{id}")
    ResponseEntity<JobSeekerDTO> getJobSeeker(@PathVariable("id") Long id,
                                              @RequestHeader("Authorization") String token);

    @GetMapping("/endusers/employer/profile/{id}")
    ResponseEntity<EmployerDTO> getEmployer(@PathVariable("id") Long id,
                                            @RequestHeader("Authorization") String token);

    @GetMapping("/endusers/employer/{id}")
    ResponseEntity<EmployerDTO> getEmployerPublic(@PathVariable("id") Long id);

    @GetMapping("/endusers/jobseeker/{id}")
    ResponseEntity<JobSeekerDTO> getJobSeekerPublic(@PathVariable("id") Long id);

    @GetMapping("/endusers/jobseeker/email/{email}")
    ResponseEntity<JobSeekerDTO> getJobSeekerByEmail(@RequestHeader("Authorization") String token,
                                                     @PathVariable("email") String email);
}