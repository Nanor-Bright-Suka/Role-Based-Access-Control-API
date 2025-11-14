package com.nanor.inventorysystem.controllers;


import com.nanor.inventorysystem.dtos.user.*;
import com.nanor.inventorysystem.services.UserService;

import jakarta. validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService){
        this.userService = userService;
    }

    @PreAuthorize("hasRole('EMPLOYEE')")
    @PutMapping("/updateUser/{id}")
    public ApiResponseDTO updateUser(@PathVariable(name = "id") UUID updateUserId, @Valid @RequestBody UserUpdateRequestDto updatedUser) {
        return userService.updateUserService(updateUserId, updatedUser);
    }


}
