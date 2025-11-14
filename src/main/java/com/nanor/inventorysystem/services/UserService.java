package com.nanor.inventorysystem.services;


import com.nanor.inventorysystem.dtos.user.*;
import com.nanor.inventorysystem.dtos.user.TokenDto.TokenResponseDto;
import com.nanor.inventorysystem.dtos.user.TokenDto.TokenRequestDto;
import java.util.UUID;

public interface
UserService {
    RegisterResponseDto registerUserService(UserRegisterDto newUser);
   TokenResponseDto loginWithEmailAndPasswordService(LoginWithEmailAndPasswordDto loginRequest);
   TokenResponseDto loginWithRefreshTokenService(TokenRequestDto refreshToken);
    ApiResponseDTO updateUserService(UUID id, UserUpdateRequestDto updateUser);
    ApiResponseDTO logoutService(TokenRequestDto logoutRequest);
}