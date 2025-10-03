package com.users.service;

import com.users.controller.UserController;
import com.users.entity.Employer;
import com.users.entity.JobSeeker;
import com.users.repository.EmployerRepository;
import com.users.repository.JobSeekerRepository;

import jakarta.persistence.EntityNotFoundException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {
	
	 private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    private JobSeekerRepository jobSeekerRepository;

    @Autowired
    private EmployerRepository employerRepository;

    @Override
    public JobSeeker saveJobSeeker(JobSeeker jobSeeker) {
        return jobSeekerRepository.save(jobSeeker);
    }

   @Override
    public Employer saveEmployer(Employer employer) {
    
    try {
        return employerRepository.save(employer);
    } catch (Exception e) {
        log.error("Failed to save employer", e);
        throw e;
    }
     
   }
    
   

    @Override
    public JobSeeker getJobSeekerById(Long id) {
        return jobSeekerRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("JobSeeker not found"));
    }

    public Employer getEmployerById(Long id) {
        return employerRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Employer not found"));
    }



    @Override
    public void deleteJobSeeker(Long id) {
        jobSeekerRepository.deleteById(id);
    }

    @Override
    public void deleteEmployer(Long id) {
        employerRepository.deleteById(id);
    }

    @Override
    public List<JobSeeker> searchJobSeekersBySkill(String skill) {
        return jobSeekerRepository.findBySkillSetContainingIgnoreCase(skill);
    }

    @Override
    public void deleteProfileById(Long id) {
        boolean deleted = jobSeekerRepository.findById(id)
            .map(js -> {
                jobSeekerRepository.delete(js);
                return true;
            })
            .orElseGet(() -> employerRepository.findById(id)
                .map(emp -> {
                    employerRepository.delete(emp);
                    return true;
                })
                .orElse(false)
            );

        if (!deleted) {
            throw new EntityNotFoundException("Profile not found with ID: " + id);
        }
    }

	

    @Override
    public Employer updateEmployerByUserName(String userName, Employer updatedEmployer) {
        Employer existing = employerRepository.findByEmail(userName)
            .orElseThrow(() -> new EntityNotFoundException("Employer not found"));

        
        if (updatedEmployer.getCompanyName() != null) {
            existing.setCompanyName(updatedEmployer.getCompanyName());
        }

        if (updatedEmployer.getAddress() != null) {
            existing.setAddress(updatedEmployer.getAddress());
        }

        if (updatedEmployer.getName() != null) {
            existing.setName(updatedEmployer.getName());
        }



        return employerRepository.save(existing);
    }
   
    @Override
    public JobSeeker updateJobSeeker(String userName, JobSeeker updatedJobSeeker) {
        JobSeeker existing = jobSeekerRepository.findByEmail(userName)
            .orElseThrow(() -> new EntityNotFoundException("JobSeeker not found"));

        if (updatedJobSeeker.getName() != null && !updatedJobSeeker.getName().isBlank()) {
            existing.setName(updatedJobSeeker.getName());
        }

        if (updatedJobSeeker.getAddress() != null) {
            existing.setAddress(updatedJobSeeker.getAddress());
        }

       
        if (updatedJobSeeker.getContactNo() != null) {
            existing.setContactNo(updatedJobSeeker.getContactNo());
        }

        if (updatedJobSeeker.getSkillSet() != null) {
            existing.setSkillSet(updatedJobSeeker.getSkillSet());
        }

//        if (updatedJobSeeker.getResumeLink() != null) {
//            existing.setResumeLink(updatedJobSeeker.getResumeLink());
//        }

        if (updatedJobSeeker.getYearofexp() > 0) {
            existing.setYearofexp(updatedJobSeeker.getYearofexp());
        }


        return jobSeekerRepository.save(existing);
    }
    
 
    @Override
    public JobSeeker getJobSeekerByEmail(String email) {
        return jobSeekerRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("JobSeeker not found for email: " + email));
    }

//    
//    @Override
//    public Employer getEmployerByUsername(String username) {
//        return employerRepository.findByEmail(username)
//            .orElseThrow(() -> new EntityNotFoundException("Employer not found"));
//    }
    
    
    @Override
    public Employer getEmployerByUsername(String username) {
        Optional<Employer> optionalEmployer = employerRepository.findByEmail(username);

        if (optionalEmployer.isEmpty()) {
            throw new EntityNotFoundException("Employer not found for username: " + username);
        }

        return optionalEmployer.get();
    }

}