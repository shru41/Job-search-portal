package com.users.repository;


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.users.entity.JobSeeker;
import com.users.entity.Role;




public interface JobSeekerRepository extends JpaRepository<JobSeeker,Long>{
	
	Optional<JobSeeker> findByEmail(String email);
	

    List<JobSeeker> findBySkillSetContainingIgnoreCase(String skill);

	
   

	

	

}