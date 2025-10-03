package com.jobapplication.service;

import com.jobapplication.dto.ApplicationDTO;
import com.jobapplication.entity.Application;
import com.jobapplication.entity.ApplicationStatus;
import com.jobapplication.exception.ApplicationNotFoundException;
import com.jobapplication.repository.ApplicationRepository;
import com.jobapplication.service.ApplicationService;
import com.jobapplication.util.ApplicationMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ApplicationServiceImpl implements ApplicationService {

    private static final Logger logger = LoggerFactory.getLogger(ApplicationServiceImpl.class);

    @Autowired
    private ApplicationRepository applicationRepository;

    @Override
    public ApplicationDTO applyForJob(ApplicationDTO dto) {
       
        
        if (dto.getAppliedDate() == null) {
            dto.setAppliedDate(LocalDate.now());
        }
        
        if (dto.getStatus() == null) {
            dto.setStatus(ApplicationStatus.APPLIED);
        }


        // Optional: prevent duplicate applications
        boolean alreadyApplied = applicationRepository.existsByJobIdAndJobSeekerId(dto.getJobId(), dto.getJobSeekerId());
        if (alreadyApplied) {
            logger.warn("Duplicate application: JobSeeker {} already applied to Job {}", dto.getJobSeekerId(), dto.getJobId());
            throw new IllegalStateException("Already applied to this job");
        }

        Application entity = ApplicationMapper.toEntity(dto);
        Application saved = applicationRepository.save(entity);
        logger.info("Application saved: jobId={}, jobSeekerId={}", saved.getJobId(), saved.getJobSeekerId());
        return ApplicationMapper.toDTO(saved);
    }

    @Override
    public List<ApplicationDTO> getApplicationsBySeeker(Long jobSeekerId) {
        List<Application> applications = applicationRepository.findByJobSeekerId(jobSeekerId);
        return applications.stream().map(ApplicationMapper::toDTO).toList();
    }

    @Override
    public List<Application> getAllApplications() {
        return applicationRepository.findAll();
    }

    @Override
    public Application getApplication(Long applicationId) throws ApplicationNotFoundException {
        Optional<Application> optional = applicationRepository.findById(applicationId);
        return optional.orElseThrow(() -> new ApplicationNotFoundException("Application not found"));
    }
    
    @Override
    public Application updateApplicationStatus(Long applicationId, ApplicationStatus newStatus) throws ApplicationNotFoundException {
        Application application = applicationRepository.findById(applicationId)
            .orElseThrow(() -> new ApplicationNotFoundException("Application not found with ID: " + applicationId));

        application.setStatus(newStatus);
        return applicationRepository.save(application);
    }
    
    public List<ApplicationDTO> getApplicationsByJob(Long jobId) {
        List<Application> apps = applicationRepository.findByJobId(jobId);
        return apps.stream().map(ApplicationMapper::toDTO).toList();
    }

}