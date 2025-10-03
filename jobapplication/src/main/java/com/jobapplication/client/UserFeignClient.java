package com.jobapplication.client;



import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import com.jobapplication.dto.EmployerDTO;
import com.jobapplication.dto.JobSeekerDTO;




@FeignClient(name = "Users")
public interface UserFeignClient {

    @GetMapping("/endusers/jobseeker/profile/{id}")
    ResponseEntity<JobSeekerDTO> getJobSeeker(@PathVariable("id") Long id,
                                              @RequestHeader("Authorization") String token);

    @GetMapping("/endusers/employer/profile/{id}")
    ResponseEntity<EmployerDTO> getEmployer(@PathVariable("id") Long id,
                                            @RequestHeader("Authorization") String token);
    

    @GetMapping("/endusers/jobseeker/email/{email}")
    ResponseEntity<JobSeekerDTO> getJobSeekerByEmail(@PathVariable("email") String email,
                                                     @RequestHeader("Authorization") String token);
}