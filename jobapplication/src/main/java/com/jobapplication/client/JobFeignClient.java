package com.jobapplication.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import com.jobapplication.dto.JobDTO;

@FeignClient(name = "job")
public interface JobFeignClient {

	@GetMapping("/jobs/basket/{jobSeekerId}")
	List<JobDTO> getJobsFromBasket(@PathVariable("jobSeekerId") Long jobSeekerId);

   @GetMapping("/jobs/{jobId}")
   JobDTO getJobById(@PathVariable("jobId") Long jobId,@RequestHeader("Authorization") String token);
    
    
      
    
   
}