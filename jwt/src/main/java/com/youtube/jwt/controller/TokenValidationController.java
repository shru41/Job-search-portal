package com.youtube.jwt.controller;

import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import com.youtube.jwt.dao.UserDao;
import com.youtube.jwt.dto.UserDTO;
import com.youtube.jwt.entity.Role;
import com.youtube.jwt.entity.User;
import com.youtube.jwt.service.JwtService;
import com.youtube.jwt.util.JwtUtil;

@RestController
@RequestMapping("/auth")
public class TokenValidationController {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserDao userDao;

    @GetMapping("/validate")
    public ResponseEntity<UserDTO> validateToken(@RequestHeader("Authorization") String token) {
        if (token == null || !token.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String jwtToken = token.substring(7);
        String username = jwtUtil.getUsernameFromToken(jwtToken);

        UserDetails userDetails = jwtService.loadUserByUsername(username);
        if (!jwtUtil.validateToken(jwtToken, userDetails)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User user = userDao.findById(username).orElseThrow();
        UserDTO dto = new UserDTO();
        dto.setUserName(user.getUserName());
        dto.setUserType(user.getUserType());
        dto.setUserFirstName(user.getUserFirstName());
        dto.setUserLastName(user.getUserLastName());
        dto.setRoles(user.getRole().stream()
                         .map(Role::getRoleName)
                         .collect(Collectors.toSet()));

        return ResponseEntity.ok(dto);
    }
    
//    @GetMapping("/validate")
//    public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String token) {
//        try {
//            if (token == null || !token.startsWith("Bearer ")) {
//                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                    .body("Missing or malformed Authorization header");
//            }
//
//            String jwtToken = token.substring(7);
//            String username = jwtUtil.getUsernameFromToken(jwtToken);
//
//            UserDetails userDetails = jwtService.loadUserByUsername(username);
//            if (!jwtUtil.validateToken(jwtToken, userDetails)) {
//                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                    .body("Token is invalid or expired");
//            }
//
//            User user = userDao.findById(username)
//                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
//
//            UserDTO dto = new UserDTO();
//            dto.setUserFirstName(user.getUserFirstName());
//            dto.setUserType(user.getUserType());
//            dto.setRoles(user.getRole().stream()
//                .map(Role::getRoleName)
//                .collect(Collectors.toSet()));
//
//            return ResponseEntity.ok(dto);
//
//        } catch (ResponseStatusException e) {
//            return ResponseEntity.status(e.getStatusCode()).body(e.getReason());
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                .body("Token validation failed: " + e.getMessage());
//        }
//    }
}