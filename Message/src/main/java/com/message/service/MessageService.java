package com.message.service;

import com.message.dto.UserDTO;
import com.message.entity.Message;

import java.util.List;

public interface MessageService {

    // ✅ Send a message with token and sender identity injected
    Message sendMessage(Message message, String token, UserDTO sender);

    // ✅ View messages received by a JobSeeker
    List<Message> getMessagesByJobSeeker(Long jobSeekerId);

    // ✅ View messages received by an Employer
    List<Message> getMessagesByEmployer(Long employerId);
}