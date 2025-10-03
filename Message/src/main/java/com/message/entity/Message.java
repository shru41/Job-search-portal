
package com.message.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "messages")
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long messageId;

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Column(name = "job_seeker_id", nullable = false)
    private Long jobSeekerId;

    @Column(name = "employer_id", nullable = false)
    private Long employerId;

    @Column(nullable = false)
    private String description;

    @Column(name = "sender_email", nullable = false)
    private String senderEmail; // ✅ Injected from JWT
    

    @Column(name = "sent_at", nullable = false)
    private LocalDateTime sentAt;
    
    @Column(name = "receiver_email", nullable = false)
    private String receiverEmail;


    @PrePersist
    protected void onCreate() {
        this.sentAt = LocalDateTime.now();
    }

    // Constructors
    public Message() {}

    public Message(Long messageId, Long jobId, Long jobSeekerId, Long employerId,
                   String description, String senderEmail, String receiverEmail,LocalDateTime sentAt) {
        this.messageId = messageId;
        this.jobId = jobId;
        this.jobSeekerId = jobSeekerId;
        this.employerId = employerId;
        this.description = description;
        this.senderEmail = senderEmail;
        this.sentAt = sentAt;
        this.receiverEmail=receiverEmail;
    }

    // Getters and Setters
    public Long getMessageId() {
        return messageId;
    }

    public void setMessageId(Long messageId) {
        this.messageId = messageId;
    }

    public Long getJobId() {
        return jobId;
    }

    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }

    public Long getJobSeekerId() {
        return jobSeekerId;
    }

    public void setJobSeekerId(Long jobSeekerId) {
        this.jobSeekerId = jobSeekerId;
    }

    public Long getEmployerId() {
        return employerId;
    }

    public String getReceiverEmail() {
		return receiverEmail;
	}

	public void setReceiverEmail(String receiverEmail) {
		this.receiverEmail = receiverEmail;
	}

	public void setEmployerId(Long employerId) {
        this.employerId = employerId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSenderEmail() {
        return senderEmail;
    }

    public void setSenderEmail(String senderEmail) {
        this.senderEmail = senderEmail;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }

	
}