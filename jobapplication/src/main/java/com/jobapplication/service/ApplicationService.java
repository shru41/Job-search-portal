package com.jobapplication.service;

import java.util.List;

import com.jobapplication.dto.ApplicationDTO;
import com.jobapplication.dto.JobBasketDTO;
import com.jobapplication.entity.Application;
import com.jobapplication.entity.ApplicationStatus;
import com.jobapplication.entity.JobBasket;
import com.jobapplication.exception.ApplicationNotFoundException;

public interface ApplicationService {

	ApplicationDTO applyForJob(ApplicationDTO application);

	

	List<ApplicationDTO> getApplicationsBySeeker(Long seekerId);

	Application getApplication(Long applicationId) throws ApplicationNotFoundException;

	List<Application> getAllApplications();



	Application updateApplicationStatus(Long applicationId, ApplicationStatus newStatus) throws ApplicationNotFoundException;



	List<ApplicationDTO> getApplicationsByJob(Long jobId);

}
