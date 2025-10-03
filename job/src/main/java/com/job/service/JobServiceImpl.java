


package com.job.service;

import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.job.client.UserClient;
import com.job.dto.EmployerDTO;
import com.job.dto.JobDTO;
import com.job.dto.JobSeekerDTO;
import com.job.dto.UserDTO;
import com.job.entity.Employer;
import com.job.entity.Job;
import com.job.entity.JobStatus;
import com.job.exception.InvalidInputException;
import com.job.exception.JobNotFoundException;
import com.job.repository.JobRepository;

@Service
public class JobServiceImpl implements JobService {

    private static final Logger logger = LoggerFactory.getLogger(JobServiceImpl.class);

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private UserClient userClient;

  /*  @Override
    public Job postJob(Job job, UserDTO user) throws InvalidInputException {
        logger.info("Posting new job: {}", job);

        // ✅ Validate basic input
        if (job == null || job.getTitle() == null || job.getTitle().isBlank()) {
            throw new InvalidInputException("Job title must not be blank");
        }

        // ✅ Fetch employer identity
        EmployerDTO employer = userClient.getEmployerByUsername(user.getUserName());
        if (employer == null || employer.getEmployerId() == null) {
            throw new InvalidInputException("Employer profile not found");
        }

        // ✅ Inject secure identity
        job.setEmployerId(employer.getEmployerId());
        job.setCompanyName(employer.getCompanyName()); // 🔐 This is the key fix
       

        logger.info("Saving job with companyName: {}", job.getCompanyName());

        // ✅ Persist job
        Job savedJob = jobRepository.save(job);
        if (savedJob == null) {
            throw new InvalidInputException("Failed to save job");
        }

        return savedJob;
    }*/
   
    
    
    @Override
    public Job postJob(Job job, UserDTO user) throws InvalidInputException {
        logger.info("Posting new job: {}", job);

        EmployerDTO employer = userClient.getEmployerByUsername(user.getUserName());

        job.setEmployerId(employer.getEmployerId());
        job.setCompanyName(employer.getCompanyName());

        logger.info("Saving job with companyName: {}", job.getCompanyName());

        return jobRepository.save(job);
    }

    @Override
    public Job createJob(JobDTO jobDTO, UserDTO user) {
        // 🔐 Fetch employer using username from validated JWT
        EmployerDTO employer = userClient.getEmployerByUsername(user.getUserName());

        // ✅ Inject backend-controlled identity
        Job job = new Job();
        job.setTitle(jobDTO.getTitle());
        job.setLocation(jobDTO.getLocation());
        job.setDescription(jobDTO.getDescription());
        job.setExperience(jobDTO.getExperience());
        job.setSalary(jobDTO.getSalary());
        job.setNoticePeriod(jobDTO.getNoticePeriod());
        job.setJobtype(jobDTO.getJobtype());

        job.setEmployerId(employer.getEmployerId()); // Injected, not trusted from client
        job.setCompanyName(employer.getCompanyName());

        return jobRepository.save(job);
    }

  

    @Override
    public void deleteJob(Long jobId) throws JobNotFoundException {
        Job job = jobRepository.findById(jobId)
            .orElseThrow(() -> new JobNotFoundException("Job with ID " + jobId + " not found"));

        jobRepository.delete(job);
    }

    @Override
    public Job getJobById(Long jobId) throws JobNotFoundException {
        return jobRepository.findById(jobId)
            .orElseThrow(() -> new JobNotFoundException("Job with ID " + jobId + " not found"));
    }

    @Override
    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    @Override
    public List<Job> getJobsByEmployer(Long employerId) {
        return jobRepository.findByEmployerId(employerId);
    }

    @Override
    public List<Job> searchJobs(String keyword) {
        if (keyword == null || keyword.isBlank()) return List.of();
        return jobRepository.searchByTitle(keyword.trim());
    }

    @Override
    public List<Job> searchJobsByLocation(String location) {
        if (location == null || location.isBlank()) return List.of();
        return jobRepository.findByLocationContainingIgnoreCase(location.trim());
    }
    
    // 🔍 Filter by Company Name
    @Override
    public List<Job> searchJobsByCompany(String companyName) {
        return jobRepository.findByCompanyNameContainingIgnoreCase(companyName);
    }


    @Override
    public JobSeekerDTO getJobSeekerProfile(Long id) {
        try {
            return userClient.getJobSeekerById(id);
        } catch (Exception e) {
            logger.error("Failed to fetch job seeker profile for ID: {}", id, e);
            return null;
        }
    }

    @Override
    public List<Employer> fetchAllEmployers() {
        try {
            return userClient.getAllEmployers();
        } catch (Exception e) {
            logger.error("Failed to fetch employers", e);
            return List.of();
        }
    }
    
    @Override
    public Job updateJob(Long jobId, JobDTO jobDTO, UserDTO user) throws JobNotFoundException {
        Job existingJob = jobRepository.findById(jobId)
            .orElseThrow(() -> new JobNotFoundException("Job with ID " + jobId + " not found"));

        // ✅ Validate ownership
        EmployerDTO employer = userClient.getEmployerByUsername(user.getUserName());
        if (employer == null || employer.getEmployerId() == null) {
            throw new InvalidInputException("Employer profile not found");
        }

        boolean isOwner = existingJob.getEmployerId().equals(employer.getEmployerId());
        boolean isAdmin = user.getRoles().contains("Admin");

        if (!isOwner && !isAdmin) {
            throw new InvalidInputException("You can only edit your own jobs");
        }

        // ✅ Update fields from DTO
        existingJob.setTitle(jobDTO.getTitle());
        existingJob.setLocation(jobDTO.getLocation());
        existingJob.setDescription(jobDTO.getDescription());
        existingJob.setExperience(jobDTO.getExperience());
        existingJob.setSalary(jobDTO.getSalary());
        existingJob.setNoticePeriod(jobDTO.getNoticePeriod());
        existingJob.setJobtype(jobDTO.getJobtype());
        
        // ✅ Inject employerId securely
        existingJob.setEmployerId(employer.getEmployerId());

        Job updatedJob = jobRepository.save(existingJob);
        logger.info("Updated job ID {} by user {}", jobId, user.getUserName());
        return updatedJob;
    }
	


	
}