package com.youtube.jwt.service;

import com.youtube.jwt.dao.UserDao;
import com.youtube.jwt.dto.UserDTO;
import com.youtube.jwt.entity.JwtRequest;
import com.youtube.jwt.entity.JwtResponse;
import com.youtube.jwt.entity.User;
import com.youtube.jwt.util.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class JwtService implements UserDetailsService {

    private final JwtUtil jwtUtil;
    private final UserDao userDao;

    public JwtService(JwtUtil jwtUtil, UserDao userDao) {
        this.jwtUtil = Objects.requireNonNull(jwtUtil);
        this.userDao = Objects.requireNonNull(userDao);
    }

    public JwtResponse createJwtToken(JwtRequest jwtRequest, AuthenticationManager authenticationManager) throws Exception {
        String userName = jwtRequest.getUserName();
        String userPassword = jwtRequest.getUserPassword();
        authenticate(userName, userPassword, authenticationManager);

        User user = userDao.findById(userName).orElseThrow(() ->
                new UsernameNotFoundException("User not found with username: " + userName));

        UserDetails userDetails = loadUserByUsername(userName);

        // Prepare custom claims
        Map<String, Object> claims = new HashMap<>();
        claims.put("userFirstName", user.getUserFirstName());
        claims.put("userLastName", user.getUserLastName());
        claims.put("userType", user.getUserType());
        claims.put("roles", user.getRole().stream()
                .map(role -> role.getRoleName())
                .collect(Collectors.toSet()));
        claims.put("sub", user.getUserName()); 

        String newGeneratedToken = jwtUtil.generateToken(userDetails, claims);

        // ✅ Populate UserDTO completely
        UserDTO userDTO = new UserDTO();
        userDTO.setUserName(user.getUserName()); 
        userDTO.setUserType(user.getUserType());
        userDTO.setUserFirstName(user.getUserFirstName());
        userDTO.setUserLastName(user.getUserLastName());
        userDTO.setRoles(user.getRole().stream()
                .map(role -> role.getRoleName())
                .collect(Collectors.toSet()));

        return new JwtResponse(userDTO, newGeneratedToken);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userDao.findById(username).orElseThrow(() ->
                new UsernameNotFoundException("User not found with username: " + username));

        return new org.springframework.security.core.userdetails.User(
                user.getUserName(), // ✅ Use userName here for consistency
                user.getUserPassword(),
                getAuthority(user)
        );
    }

    private Set<SimpleGrantedAuthority> getAuthority(User user) {
        Set<SimpleGrantedAuthority> authorities = new HashSet<>();
        user.getRole().forEach(role ->
                authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getRoleName()))
        );
        return authorities;
    }

    private void authenticate(String userName, String userPassword, AuthenticationManager authenticationManager) throws Exception {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(userName, userPassword));
        } catch (DisabledException e) {
            throw new Exception("USER_DISABLED", e);
        } catch (BadCredentialsException e) {
            throw new Exception("INVALID_CREDENTIALS", e);
        }
    }
}