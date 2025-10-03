package com.job.util;


import com.job.dto.JobDTO;
import com.job.entity.Job;

public class JobMapper {

    public static JobDTO toDTO(Job job) {
        if (job == null) return null;

        return new JobDTO(
            job.getJobId(),
            job.getTitle(),
            job.getLocation(),
            job.getDescription(),
            job.getExperience(),
            job.getSalary(),
            job.getNoticePeriod(),
            job.getJobtype(),
            job.getCompanyName(),
            job.getEmployerId()
           
        );
    }

    public static Job toEntity(JobDTO jobDTO) {
        if (jobDTO == null) return null;

        Job job = new Job();
        job.setJobId(jobDTO.getJobId());
        job.setTitle(jobDTO.getTitle());
        job.setLocation(jobDTO.getLocation());
        job.setDescription(jobDTO.getDescription());
        job.setExperience(jobDTO.getExperience());
        job.setSalary(jobDTO.getSalary());
        job.setNoticePeriod(jobDTO.getNoticePeriod());
        job.setJobtype(jobDTO.getJobtype());
        job.setCompanyName(jobDTO.getCompanyName());
       
        job.setEmployerId(jobDTO.getEmployerId());
        

        return job;
    }
}