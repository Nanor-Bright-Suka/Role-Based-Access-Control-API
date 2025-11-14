package com.nanor.inventorysystem.controllers;

import com.nanor.inventorysystem.dtos.user.ApiResponseDTO;
import com.nanor.inventorysystem.dtos.user.RoleAssignmentDTO;
import com.nanor.inventorysystem.dtos.user.UserInformationDto;
import com.nanor.inventorysystem.services.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;


@RestController
@RequestMapping("/api/v1")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService){
        this.adminService = adminService;
    }

    @PreAuthorize("hasRole('ADMIN') or hasRole('HR')")
    @GetMapping("/admin/allUsers")
    public ResponseEntity<List<UserInformationDto>> getAllUsers(){
        return ResponseEntity.ok(adminService.getAllUserService());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/admin/users/{userId}/roles")
    public ResponseEntity<ApiResponseDTO> assignRole(
            @PathVariable UUID userId,
           @Valid @RequestBody RoleAssignmentDTO roleName) {
        return ResponseEntity.ok(adminService.assignRoleToUser(userId, roleName.getRoleName()));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/admin/users/{userId}")
    public ResponseEntity<ApiResponseDTO> deleteUser(@PathVariable UUID userId) {
        ApiResponseDTO response = adminService.deleteUser(userId);
        return ResponseEntity.ok(response);
    }



}
