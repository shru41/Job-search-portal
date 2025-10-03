package com.message.client;


import com.message.dto.UserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "jwt") 
public interface JwtValidationClient {

    @GetMapping("auth/validate")
    ResponseEntity<UserDTO> validateToken(@RequestHeader("Authorization") String token);
}