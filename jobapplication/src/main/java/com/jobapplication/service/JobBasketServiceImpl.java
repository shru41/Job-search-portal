package com.jobapplication.service;

import com.jobapplication.client.JobFeignClient;
import com.jobapplication.dto.JobDTO;
import com.jobapplication.entity.JobBasket;
import com.jobapplication.exception.ApplicationNotFoundException;
import com.jobapplication.repository.JobBasketRepository;
import com.jobapplication.service.JobBasketService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class JobBasketServiceImpl implements JobBasketService {

    @Autowired
    private JobBasketRepository jobBasketRepository;

    @Autowired
    private JobFeignClient jobFeignClient;

//    @Override
//    public List<JobDTO> viewJobBasket(Long jobSeekerId, String token) {
//        List<JobBasket> basketItems = jobBasketRepository.findByJobSeekerId(jobSeekerId);
//
//        return basketItems.stream()
//                .map(JobBasket::getJobId)
//                .distinct()
//                .map(jobId -> {
//                    try {
//                        return jobFeignClient.getJobById(jobId, token);
//                    } catch (Exception e) {
//                     
//                        return null;
//                    }
//                })
//                .filter(Objects::nonNull)
//                .collect(Collectors.toList());
//    }
    
    
    @Override
    public List<JobDTO> viewJobBasket(Long jobSeekerId, String token) {
        List<JobBasket> basketItems = jobBasketRepository.findByJobSeekerId(jobSeekerId);

        return basketItems.stream()
            .map(JobBasket::getJobId)
            .distinct()
            .map(jobId -> {
                try {
                    return jobFeignClient.getJobById(jobId, token); // ✅ Use this method
                } catch (Exception e) {
                    System.err.println("Failed to fetch job " + jobId + ": " + e.getMessage());
                    return null;
                }
            })
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
    }

    //original
    @Override
    public void addToBasket(Long jobSeekerId, Long jobId) {
        JobBasket basket = new JobBasket();
        basket.setJobSeekerId(jobSeekerId);
        basket.setJobId(jobId);
        jobBasketRepository.save(basket);
    }
    
//    @Override
//    public JobBasket addToBasket(Long jobSeekerId, JobDTO jobDTO) throws InvalidInputException {
//        logger.info("Adding job to basket: jobId={}, jobSeekerId={}", jobDTO.getJobId(), jobSeekerId);
//
//        // ✅ Validate input
//        if (jobDTO == null || jobDTO.getJobId() == null || jobDTO.getTitle() == null || jobDTO.getCompanyName() == null) {
//            throw new InvalidInputException("Incomplete job details");
//        }
//
//        // ✅ Create basket entry with secure injection
//        JobBasket basket = new JobBasket();
//        basket.setJobSeekerId(jobSeekerId);
//        basket.setJobId(jobDTO.getJobId());
//        basket.setTitle(jobDTO.getTitle());
//        basket.setCompanyName(jobDTO.getCompanyName());
//        basket.setLocation(jobDTO.getLocation());
//        basket.setExperience(jobDTO.getExperience());
//
//        // Convert salary to string safely
//        basket.setSalary(jobDTO.getSalary() != null ? jobDTO.getSalary().toString() : "N/A");
//
//        JobBasket savedBasket = jobBasketRepository.save(basket);
//        if (savedBasket == null) {
//            throw new InvalidInputException("Failed to save basket entry");
//        }
//
//        logger.info("Saved basket entry for jobId={} with companyName={}", jobDTO.getJobId(), jobDTO.getCompanyName());
//        return savedBasket;
//    }

    @Override
    public void removeJobFromBasket(Long basketId) throws ApplicationNotFoundException {
        if (!jobBasketRepository.existsById(basketId)) {
            throw new ApplicationNotFoundException("Basket item not found");
        }
        jobBasketRepository.deleteById(basketId);
    }
    
    
}