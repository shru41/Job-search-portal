package com.jobapplication.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jobapplication.dto.JobBasketDTO;
import com.jobapplication.entity.JobBasket;

public interface JobBasketRepository extends JpaRepository<JobBasket,Long> {

	JobBasket save(JobBasket jobBasket);
	
	List<JobBasket> findByJobSeekerId(Long jobSeekerId);

	 



	

}
