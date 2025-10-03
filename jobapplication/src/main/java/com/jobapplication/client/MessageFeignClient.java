package com.jobapplication.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.jobapplication.dto.MessageDTO;

@FeignClient(name = "Message")
public interface MessageFeignClient {

    @PostMapping("/api/messages")
    void sendMessage(@RequestBody MessageDTO message);
}