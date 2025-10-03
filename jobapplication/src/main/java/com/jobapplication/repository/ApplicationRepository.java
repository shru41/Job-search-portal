package com.jobapplication.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jobapplication.dto.ApplicationDTO;
import com.jobapplication.entity.Application;

public interface ApplicationRepository extends JpaRepository<Application,Long>
{

	List<Application> findByJobSeekerId(Long seekerId);

	boolean existsByJobIdAndJobSeekerId(Long jobId, Long jobSeekerId);

	List<Application> findByJobId(Long jobId);

}
