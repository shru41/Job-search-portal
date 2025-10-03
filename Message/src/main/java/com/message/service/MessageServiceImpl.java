//package com.message.service;
//
//import com.message.client.UserFeignClient;
//import com.message.dto.EmployerDTO;
//import com.message.dto.JobSeekerDTO;
//import com.message.dto.UserDTO;
//import com.message.entity.Message;
//import com.message.exception.InvalidMessageException;
//import com.message.repository.MessageRepository;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.time.LocalDateTime;
//import java.util.List;
//
//@Service
//public class MessageServiceImpl implements MessageService {
//
//    private static final Logger log = LoggerFactory.getLogger(MessageServiceImpl.class);
//
//    @Autowired
//    private MessageRepository messageRepository;
//
//    @Autowired
//    private UserFeignClient userFeignClient;
//
//    @Override
//    public Message sendMessage(Message message, String token, UserDTO sender) {
//        // ✅ Validate required fields
//        if (message.getDescription() == null || message.getDescription().trim().isEmpty()) {
//            throw new InvalidMessageException("Message description cannot be empty.");
//        }
//        if (message.getJobId() == null || message.getJobSeekerId() == null || message.getEmployerId() == null) {
//            throw new InvalidMessageException("Job ID, Job Seeker ID, and Employer ID must be provided.");
//        }
//
//        // 🔐 Fetch profiles via Feign
//        JobSeekerDTO jobSeeker = userFeignClient.getJobSeeker(message.getJobSeekerId(), token).getBody();
//        EmployerDTO employer = userFeignClient.getEmployer(message.getEmployerId(), token).getBody();
//
//        if (jobSeeker == null || employer == null) {
//            throw new InvalidMessageException("Invalid JobSeeker or Employer ID.");
//        }
//
//        // ✅ Inject sender identity from validated token
//        if (sender.getUserName() == null || sender.getUserName().isBlank()) {
//            throw new InvalidMessageException("Sender email must be injected from token.");
//        }
//        message.setSenderEmail(sender.getUserName());
//
//        // ✅ Role-aware enrichment
//        String senderName;
//        String receiverName;
//
//        if (sender.getRoles().contains("Employer")) {
//            senderName = employer.getOrganizationName() != null ? employer.getOrganizationName() : sender.getUserName();
//            receiverName = jobSeeker.getName() != null ? jobSeeker.getName() : "JobSeeker";
//        } else if (sender.getRoles().contains("JobSeeker")) {
//            senderName = jobSeeker.getName() != null ? jobSeeker.getName() : sender.getUserName();
//            receiverName = employer.getOrganizationName() != null ? employer.getOrganizationName() : "Employer";
//        } else {
//            senderName = sender.getUserName();
//            receiverName = "Unknown";
//        }
//
//        String enrichedDescription = "From " + senderName + " to " + receiverName + ": " + message.getDescription();
//        message.setDescription(enrichedDescription);
//
//        // ✅ Timestamp injection
//        message.setSentAt(LocalDateTime.now());
//
//        // ✅ Persist message
//        Message saved = messageRepository.save(message);
//        log.info("Message saved: {}", saved);
//        return saved;
//    }
//
//    @Override
//    public List<Message> getMessagesByJobSeeker(Long jobSeekerId) {
//        return messageRepository.findByJobSeekerId(jobSeekerId);
//    }
//
//    @Override
//    public List<Message> getMessagesByEmployer(Long employerId) {
//        return messageRepository.findByEmployerId(employerId);
//    }
//}


package com.message.service;

import com.message.entity.Message;
import com.message.dto.UserDTO;
import com.message.repository.MessageRepository;
import com.message.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageServiceImpl implements MessageService {

    @Autowired
    private MessageRepository messageRepository;

    @Override
    public Message sendMessage(Message message, String token, UserDTO user) {
        // senderEmail and receiverEmail already injected in controller
        return messageRepository.save(message);
    }

    @Override
    public List<Message> getMessagesByJobSeeker(Long jobSeekerId) {
        return messageRepository.findByJobSeekerId(jobSeekerId);
    }

    @Override
    public List<Message> getMessagesByEmployer(Long employerId) {
        return messageRepository.findByEmployerId(employerId);
    }
}