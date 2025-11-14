package com.nanor.inventorysystem.dtos.user;

public class RegisterResponseDto {

    private final String username;
    private final String email;
    private final String message;

    public RegisterResponseDto(String username, String email) {
        this.username = username;
        this.email = email;
        this.message = String.format("New user %s with email %s has been registered successfully", username, email);
    }


    public String getUsername(){return username;}
    public String getEmail(){return email;}
    public String getMessage(){return message;}


}
