package com.nanor.inventorysystem.dtos.user;

import java.util.Set;
import java.util.UUID;

public class UserInformationDto {

    private UUID id;
    private  String username;
    private String email;
    private Set<String> roles;

    public String getUsername() {return username;}
    public String getEmail() {return email;}
    public Set<String> getRoles() { return roles; }

    public void setUsername(String username) {this.username = username;}
    public void setEmail(String email) {this.email = email;}
    public void setRoles(Set<String> roles) {this.roles = roles;}


}
