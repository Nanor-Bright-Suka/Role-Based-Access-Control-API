package com.nanor.inventorysystem.mapper;

import com.nanor.inventorysystem.config.SecurityEnvironments;
import com.nanor.inventorysystem.entities.RefreshTokens;
import com.nanor.inventorysystem.entities.UserEntity;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Component
public class RefreshTokenMapper {

    private  final SecurityEnvironments securityEnvironments;

    public RefreshTokenMapper(SecurityEnvironments securityEnvironments) {
        this.securityEnvironments = securityEnvironments;
    }


    public RefreshTokens toRefreshTokenEntity(UserEntity user) {
        String tokenString = UUID.randomUUID().toString();

        RefreshTokens refreshToken = new RefreshTokens();
        refreshToken.setUser(user);
        refreshToken.setToken(tokenString);
        refreshToken.setCreatedAt(Instant.now());
        refreshToken.setExpiresAt(Instant.now().plus(securityEnvironments.getRefreshTokenExpiresInDays(), ChronoUnit.MINUTES));
        refreshToken.setAvailable(true);

        return refreshToken;
    }



}
