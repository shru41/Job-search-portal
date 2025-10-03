package com.users.util;

import com.users.dto.EmployerDTO;
import com.users.dto.JobSeekerDTO;
import com.users.entity.Employer;
import com.users.entity.JobSeeker;

public class UserMapper {

    public static JobSeekerDTO toDto(JobSeeker seeker) {
        JobSeekerDTO dto = new JobSeekerDTO();
       
        dto.setJobSeekerId(seeker.getJobSeekerId());
        dto.setName(seeker.getName());
        dto.setEmail(seeker.getEmail());
        dto.setContactNo(seeker.getContactNo());
        dto.setSkillSet(seeker.getSkillSet());
       // dto.setResumeLink(seeker.getResumeLink());
        dto.setYearofExp(seeker.getYearofexp());
        dto.setAddress(seeker.getAddress());
        return dto;
    }

    public static EmployerDTO toDto(Employer employer) {
        EmployerDTO dto = new EmployerDTO();
        dto.setEmployerId(employer.getEmployerId());
        dto.setEmail(employer.getEmail());
        dto.setCompanyName(employer.getCompanyName());

        dto.setAddress(employer.getAddress());
        return dto;
    }
}