package com.jobapplication.client;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

import com.jobapplication.dto.UserDTO;

@FeignClient(name = "jwt") // 🔁 Replace with your actual JWT microservice name registered in Eureka
public interface JwtValidationClient {

    @GetMapping("/auth/validate") // 🔁 Adjust path if your JWT microservice exposes a different endpoint
    ResponseEntity<UserDTO> validateToken(@RequestHeader("Authorization") String token);
}