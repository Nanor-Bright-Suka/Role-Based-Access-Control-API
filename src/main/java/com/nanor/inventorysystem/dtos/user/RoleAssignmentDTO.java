package com.nanor.inventorysystem.dtos.user;

import jakarta.validation.constraints.NotNull;

public class RoleAssignmentDTO {
    @NotNull(message = "RoleName must not be empty")
    private String roleName;
    public String getRoleName(){return roleName;}
    public void setRoleName(String roleName) {this.roleName = roleName;}
}
