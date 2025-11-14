package com.nanor.inventorysystem.controllers;

import com.nanor.inventorysystem.dtos.user.*;
import com.nanor.inventorysystem.dtos.user.TokenDto.TokenResponseDto;
import com.nanor.inventorysystem.dtos.user.TokenDto.TokenRequestDto;
import com.nanor.inventorysystem.services.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;



@RestController
@RequestMapping("/api/v1")
public class AuthController {

    public final UserService userService;

    public AuthController(UserService userService){
        this.userService = userService;
    }

    @PostMapping("/auth/register")
    public RegisterResponseDto registerUser(@Valid @RequestBody UserRegisterDto newUser){
        return userService.registerUserService(newUser);
    }

    @PostMapping("/auth/login")
    public ResponseEntity<TokenResponseDto> loginUser(@Valid @RequestBody LoginWithEmailAndPasswordDto loginRequest){
        return ResponseEntity.ok(userService.loginWithEmailAndPasswordService(loginRequest));
    }

    @PostMapping("/auth/refresh")
    public ResponseEntity<TokenResponseDto> refreshToken(@Valid @RequestBody TokenRequestDto refreshToken){
        return ResponseEntity.ok(userService.loginWithRefreshTokenService(refreshToken));
    }

    @PostMapping("/auth/logout")
    public ResponseEntity<ApiResponseDTO> logoutUser(@Valid @RequestBody TokenRequestDto logoutRequest) {
        return ResponseEntity.ok(userService.logoutService(logoutRequest));
    }

}
