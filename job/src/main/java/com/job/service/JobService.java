package com.job.service;

import java.util.List;

import com.job.dto.JobDTO;
import com.job.dto.JobSeekerDTO;
import com.job.dto.UserDTO;
import com.job.entity.Employer;
import com.job.entity.Job;
import com.job.exception.InvalidInputException;
import com.job.exception.JobNotFoundException;

public interface JobService {  

    // ✅ Delete job by ID
    void deleteJob(Long jobId) throws JobNotFoundException;

    // ✅ Fetch job by ID
    Job getJobById(Long jobId) throws JobNotFoundException;

    // ✅ Fetch all jobs
    List<Job> getAllJobs();

    // ✅ Fetch jobs by employer ID
    List<Job> getJobsByEmployer(Long employerId);

    // ✅ Search jobs by keyword
    List<Job> searchJobs(String keyword);

    // ✅ Search jobs by location
    List<Job> searchJobsByLocation(String location);

    // ✅ Fetch job seeker profile by ID (via Users microservice)
    JobSeekerDTO getJobSeekerProfile(Long id);

    // ✅ Fetch all employers (via Users microservice)
    List<Employer> fetchAllEmployers();

	Job updateJob(Long jobId, JobDTO jobDTO, UserDTO user) throws JobNotFoundException;


	List<Job> searchJobsByCompany(String companyName);


	Job createJob(JobDTO jobDTO, UserDTO user);

	Job postJob(Job jobPayload, UserDTO user);


	

	
	

	
}