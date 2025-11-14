package com.nanor.inventorysystem.dtos.user;

import jakarta.validation.constraints.NotBlank;

public class TokenDto {


    public static class TokenRequestDto {
        @NotBlank(message = "Should not be empty")
        private String refreshToken;

        public TokenRequestDto(String refreshToken) {
            this.refreshToken = refreshToken;
        }

        public String getRefreshToken() {return refreshToken;}
        public void setRefreshToken(String refreshToken) {this.refreshToken = refreshToken;}

    }


    public static class TokenResponseDto {
        @NotBlank(message = "Should not be empty")
        private final String accessToken;

        @NotBlank(message = "Should not be empty")
        private final String refreshToken;


        public TokenResponseDto(String accessToken,String refreshToken) {
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
        }
        public String getAccessToken() {return accessToken;}
        public String getRefreshToken() {return refreshToken;}

    }


}
