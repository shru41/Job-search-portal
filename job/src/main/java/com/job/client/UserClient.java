package com.job.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.job.dto.EmployerDTO;
import com.job.dto.JobSeekerDTO;
import com.job.entity.Employer;

@FeignClient(name = "Users")
public interface UserClient {

    @GetMapping("/endusers/employers")
    List<Employer> getAllEmployers();

//    @GetMapping("/endusers/employer/email/{email}")
//    EmployerDTO getEmployerByEmail(@PathVariable("email") String email);
    
  
        @GetMapping("/endusers/username/{username}")
        EmployerDTO getEmployerByUsername(@PathVariable("username") String username);
   
       
    @GetMapping("/endusers/jobseeker/{id}")
    JobSeekerDTO getJobSeekerById(@PathVariable("id") Long id);

    @GetMapping("/endusers/jobseeker/email/{email}")
    JobSeekerDTO getJobSeekerByEmail(@PathVariable("email") String email); // ✅ FIXED

    @GetMapping("/endusers/jobseeker/email/{email}")
	EmployerDTO getEmployerByEmail(String userName);



	
}