package com.youtube.jwt.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import com.youtube.jwt.dto.UserDTO;

import javax.crypto.SecretKey;

import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class JwtUtil {

    // 🔐 Inject base64-encoded secret from config
    @Value("${jwt.secret}")
    private String secret;

    private SecretKey signingKey;

    // 🔧 Initialize signing key once
    @PostConstruct
    public void init() {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    // ⏳ Token validity: 5 hours
    private static final long TOKEN_VALIDITY = 5 * 60 * 60 * 1000;

    // 🔹 Basic token generation with roles
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", userDetails.getAuthorities());
        return buildToken(claims, userDetails.getUsername());
    }

    // 🔹 Custom claims token generation
    public String generateToken(UserDetails userDetails, Map<String, Object> claims) {
        return buildToken(claims, userDetails.getUsername());
    }

    // 🔧 Token builder
    private String buildToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + TOKEN_VALIDITY))
                .signWith(signingKey, SignatureAlgorithm.HS512)
                .compact();
    }

    // 🔍 Extract username
    public String getUsernameFromToken(String token) {
        return getClaimFromToken(token, Claims::getSubject);
    }

    // 🔍 Extract expiration
    public Date getExpirationDateFromToken(String token) {
        return getClaimFromToken(token, Claims::getExpiration);
    }

    // 🔍 Generic claim extractor
    public <T> T getClaimFromToken(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = getAllClaimsFromToken(token);
        return claimsResolver.apply(claims);
    }
    
    public Claims extractAllClaims(String token) {
        return getAllClaimsFromToken(token);
    }

    // 🔍 Parse all claims securely
    private Claims getAllClaimsFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(signingKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // ✅ Validate token
    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = getUsernameFromToken(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }
    
    public UserDTO extractUserDTO(String token) {
        Claims claims = extractAllClaims(token);

        String userName = claims.getSubject(); // email
        String firstName = (String) claims.get("userFirstName");
        String lastName = (String) claims.get("userLastName");

        @SuppressWarnings("unchecked")
        Collection<Map<String, String>> rolesRaw = (Collection<Map<String, String>>) claims.get("roles");

        Set<String> roles = rolesRaw.stream()
            .map(roleMap -> roleMap.get("authority"))
            .collect(Collectors.toSet());

        return new UserDTO(userName, firstName, lastName, roles);
    }

    // ⏳ Check expiration
    private Boolean isTokenExpired(String token) {
        final Date expiration = getExpirationDateFromToken(token);
        return expiration.before(new Date());
    }
}