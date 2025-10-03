package com.job.repository;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.job.entity.Job;

import feign.Param;

public interface JobRepository extends JpaRepository<Job,Long> {
	
	List<Job> findByEmployerId(Long employerId);
	
	List<Job> findByLocationContainingIgnoreCase(String location);
	
	
    @Query("SELECT j FROM Job j WHERE LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Job> searchByTitle(@Param("keyword") String keyword);

	List<Job> findByCompanyNameContainingIgnoreCase(String companyName);
	


	

	


}
