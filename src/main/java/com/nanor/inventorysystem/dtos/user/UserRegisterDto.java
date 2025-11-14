package com.nanor.inventorysystem.dtos.user;

import jakarta.validation.constraints.*;

public class UserRegisterDto {

    @NotBlank(message= "username must not be empty")
    private String username;

    @NotBlank(message= "password must not be empty")
    @Size(min=8, message="password must be at least 8 characters long")
    private String password;

    @Email(message="email should be valid")
    @NotBlank(message= "email must not be empty")
    private String email;


    public UserRegisterDto(){}


    public String getUsername(){return username;}
    public String getEmail(){return email;}
    public String getPassword(){return password;}


    public void setUsername(String username){this.username = username;}
    public void setEmail(String email){this.email = email;}
    public void setPassword(String password){this.password = password;}


}
