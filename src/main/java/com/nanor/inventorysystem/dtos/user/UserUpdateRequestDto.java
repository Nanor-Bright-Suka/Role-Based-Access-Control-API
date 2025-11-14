package com.nanor.inventorysystem.dtos.user;

import jakarta.validation.constraints.NotBlank;

public class UserUpdateRequestDto {
    @NotBlank(message= "username must not be empty")
    private String username;
    public UserUpdateRequestDto (){}
    public String getUsername(){return username;}
    public void setUsername(String username){this.username = username;}
}
