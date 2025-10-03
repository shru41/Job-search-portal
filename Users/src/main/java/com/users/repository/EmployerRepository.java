package com.users.repository;

import com.users.entity.Employer;
import com.users.entity.JobSeeker;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmployerRepository extends JpaRepository<Employer, Long> {

    Optional<Employer> findByEmail(String email);

	
    
    

	
	
}