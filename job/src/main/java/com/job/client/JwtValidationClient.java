package com.job.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

import com.job.dto.UserDTO;

@FeignClient(name = "jwt")
public interface JwtValidationClient {

    @GetMapping("/auth/validate")
    UserDTO validateToken(@RequestHeader("Authorization") String token);
}