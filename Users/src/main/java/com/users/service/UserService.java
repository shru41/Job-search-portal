package com.users.service;

import com.users.dto.EmployerDTO;
import com.users.dto.JobSeekerDTO;
import com.users.dto.UserDTO;
import com.users.entity.Employer;
import com.users.entity.JobSeeker;

import java.util.List;
import java.util.Map;

public interface UserService {

    JobSeeker saveJobSeeker(JobSeeker jobSeeker);

    Employer saveEmployer(Employer employer);

    JobSeeker getJobSeekerById(Long id);

    Employer getEmployerById(Long id);

//   JobSeeker updateJobSeeker(Long id, JobSeeker updatedJobSeeker);
//
//    Employer updateEmployer(Long id, Employer updatedEmployer);

    void deleteJobSeeker(Long id);

    void deleteEmployer(Long id);

    List<JobSeeker> searchJobSeekersBySkill(String skill);

	void deleteProfileById(Long id);

	Employer updateEmployerByUserName(String userName, Employer employer);

	JobSeeker updateJobSeeker(String userName, JobSeeker jobSeeker);

	

	JobSeeker getJobSeekerByEmail(String email);


	Employer getEmployerByUsername(String username);

	
	

	
	


	


}