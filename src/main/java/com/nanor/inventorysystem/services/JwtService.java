package com.nanor.inventorysystem.services;

import com.nanor.inventorysystem.config.SecurityEnvironments;
import com.nanor.inventorysystem.entities.UserEntity;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;


@Service
public class JwtService {

    private final SecurityEnvironments securityEnvironments;
    private final SecretKey key;

    @Autowired
    public JwtService(SecurityEnvironments securityEnvironments){
        this.securityEnvironments = securityEnvironments;
        this.key = Keys.hmacShaKeyFor(securityEnvironments.getTokenSecret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateTokenFromUser(UserEntity user) {
        Set<String> authorities = user.getRoles().stream()
                .map(role -> "ROLE_" + role.getName())
                .collect(Collectors.toSet());
        return Jwts.builder()
                .setSubject(user.getEmail())
                .claim("Authorities", authorities)
                .setIssuedAt(new Date())
                .setExpiration(Date.from(Instant.now().plus(securityEnvironments.getTokenExpiresInMinutes(), ChronoUnit.MINUTES)))
                .signWith(key, SignatureAlgorithm.HS512)
                .compact();
    }


        public String extractUsername(String token) {
            return extractClaim(token, Claims::getSubject);
        }

        public Date extractExpiration(String token) {
            return extractClaim(token, Claims::getExpiration);
        }

        public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
            final Claims claims = extractAllClaims(token);
            return claimsResolver.apply(claims);
        }

        public Claims extractAllClaims(String token) {
            return Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        }

        private Boolean isTokenExpired(String token) {
            return extractExpiration(token).before(new Date());
        }

        public Boolean isTokenValid(String token, String username) {
            final String extractedUsername = extractUsername(token);
            return (extractedUsername.equals(username) && !isTokenExpired(token));
        }



}
