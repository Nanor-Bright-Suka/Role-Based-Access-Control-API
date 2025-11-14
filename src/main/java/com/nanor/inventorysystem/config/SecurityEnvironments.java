package com.nanor.inventorysystem.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class    SecurityEnvironments{

    public  String tokenSecret;
    public  Integer tokenExpiresInMinutes;
    public  Integer refreshTokenExpiresInDays;

    @Autowired
    public SecurityEnvironments(
            @Value("${token.secret}") String tokenSecret,
            @Value("${token.expiration-in-minutes}") Integer tokenExpiresInMinutes,
            @Value("${token.refresh.expiration-in-days}") Integer refreshTokenExpiresInDays
    ){
       this.tokenSecret = tokenSecret;
        this.tokenExpiresInMinutes= tokenExpiresInMinutes;
        this.refreshTokenExpiresInDays= refreshTokenExpiresInDays;
    }


    public String getTokenSecret() {return tokenSecret;}
    public Integer getTokenExpiresInMinutes() {return tokenExpiresInMinutes;}
    public Integer getRefreshTokenExpiresInDays() {return refreshTokenExpiresInDays;}



}
