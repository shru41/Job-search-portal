package com.jobapplication.util;

import com.jobapplication.dto.JobBasketDTO;
import com.jobapplication.entity.JobBasket;

public class JobBasketMapper {

    public static JobBasketDTO toDTO(JobBasket basket) {
        return new JobBasketDTO(
       basket.getBasketId(),
       basket.getJobId(),
       basket.getJobSeekerId() 
      // basket.getTitle(), basket.getCompanyName(), basket.getLocation(), basket.getExperience(),
//            basket.getSalary()
       );
   }

    public static JobBasket toEntity(JobBasketDTO dto) {
        JobBasket basket = new JobBasket();
        basket.setJobId(dto.getJobId());
        basket.setJobSeekerId(dto.getJobSeekerId());
//        basket.setTitle(dto.getTitle());
//        basket.setCompanyName(dto.getCompanyName());
//        basket.setLocation(dto.getLocation());
//        basket.setExperience(dto.getExperience());
//        basket.setSalary(dto.getSalary());
//        
        
        return basket;
    }
}