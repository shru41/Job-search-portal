package com.message.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.message.entity.Message;

public interface MessageRepository extends JpaRepository<Message,Long> {
	
	List<Message> findByJobSeekerId(Long jobSeekerId);
	
	List<Message> findByEmployerId(Long employerId);
	

}
