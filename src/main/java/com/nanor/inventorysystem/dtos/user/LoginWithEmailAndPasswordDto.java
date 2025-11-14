package com.nanor.inventorysystem.dtos.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class LoginWithEmailAndPasswordDto {

    @NotBlank(message = "Email must not be empty")
    @Email(message = "Email should be valid")
    private String email;

    @NotBlank(message = "Password must not be empty")
    private String password;

    public LoginWithEmailAndPasswordDto(){}

    public String getEmail(){return email;}
    public String getPassword(){return password;}

    public void setEmail(String email){this.email = email;}
    public void setPassword(String password){this.password  = password;}


}
