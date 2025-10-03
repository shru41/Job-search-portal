package com.jobapplication.service;

import com.jobapplication.dto.JobDTO;
import com.jobapplication.entity.JobBasket;
import com.jobapplication.exception.ApplicationNotFoundException;

import java.util.List;

import org.springframework.boot.autoconfigure.batch.BatchProperties.Job;

public interface JobBasketService {
    
    //JobBasket addToBasket(Long jobSeekerId, JobDTO jobDTO);
    void removeJobFromBasket(Long basketId) throws ApplicationNotFoundException;
	List<JobDTO> viewJobBasket(Long jobSeekerId, String token);
	void addToBasket(Long jobSeekerId, Long jobId);
	
}