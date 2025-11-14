package com.nanor.inventorysystem.services;


import com.nanor.inventorysystem.dtos.user.*;
import com.nanor.inventorysystem.entities.RefreshTokens;
import com.nanor.inventorysystem.entities.UserEntity;
import com.nanor.inventorysystem.exceptions.InvalidCredentialsException;
import com.nanor.inventorysystem.exceptions.InvalidRefreshTokenException;
import com.nanor.inventorysystem.exceptions.ResourceNotFoundException;
import com.nanor.inventorysystem.mapper.RefreshTokenMapper;
import com.nanor.inventorysystem.mapper.UserMapper;
import com.nanor.inventorysystem.repositories.RefreshTokenRepository;
import com.nanor.inventorysystem.repositories.UserRepository;
import com.nanor.inventorysystem.dtos.user.TokenDto.TokenResponseDto;
import com.nanor.inventorysystem.dtos.user.TokenDto.TokenRequestDto;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


import java.time.Instant;
import java.util.UUID;

@Service
public class UserServiceImpl  implements UserService{

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final RefreshTokenMapper refreshTokenMapper;
    private final UserMapper userMapper;

    public UserServiceImpl (UserRepository userRepository, PasswordEncoder passwordEncoder, RefreshTokenRepository refreshTokenRepository, JwtService jwtService, RefreshTokenMapper refreshTokenMapper, UserMapper userMapper)
    {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
        this.userMapper = userMapper;
        this.refreshTokenMapper = refreshTokenMapper;
    }


    @Transactional
    @Override
    public RegisterResponseDto registerUserService(UserRegisterDto newUser)
    {
       UserEntity newEntity = userMapper.toEntity(newUser);
        String encodedPassword = passwordEncoder.encode(newEntity.getPassword());
        newEntity.setPassword(encodedPassword);
       userRepository.save(newEntity);
        return userMapper.toResponseDto(newEntity);
    }

    @Transactional
    @Override
     public TokenResponseDto loginWithEmailAndPasswordService(LoginWithEmailAndPasswordDto loginRequest){
        UserEntity user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password!"));
        boolean passwordAuth = passwordEncoder.matches(loginRequest.getPassword(), user.getPassword());
      if(!passwordAuth){
          throw new InvalidCredentialsException("Invalid email or password!");
    }

      String newAccessToken = jwtService.generateTokenFromUser(user);
        RefreshTokens newRefreshToken = refreshTokenMapper.toRefreshTokenEntity(user);
        refreshTokenRepository.disableOldRefreshTokens(user.getId());
        refreshTokenRepository.save(newRefreshToken);

    return new TokenResponseDto(newAccessToken,newRefreshToken.getToken());
    }


    @Transactional
    @Override
    public TokenResponseDto loginWithRefreshTokenService(TokenRequestDto requestToken) {
        RefreshTokens refreshToken = refreshTokenRepository.findByTokenAndAvailableTrue(requestToken.getRefreshToken())
            .orElseThrow(() -> new InvalidRefreshTokenException("Refresh token not found or invalid"));

        if (refreshToken.getExpiresAt().isBefore(Instant.now())) {
            throw new InvalidRefreshTokenException("Refresh token expired. Please login again.");
        }

        String newAccessToken = jwtService.generateTokenFromUser(refreshToken.getUser());
        RefreshTokens newRefreshToken = refreshTokenMapper.toRefreshTokenEntity(refreshToken.getUser());
        UserEntity user = refreshToken.getUser();
        refreshTokenRepository.disableOldRefreshTokens(user.getId());
        refreshTokenRepository.save(newRefreshToken);
        return new TokenResponseDto(newAccessToken, newRefreshToken.getToken());
    }

    @Transactional
    @Override
    public ApiResponseDTO updateUserService (UUID id, UserUpdateRequestDto updatedUser){
       UserEntity existingUser = userRepository.findById(id)
               .orElseThrow(()-> new ResourceNotFoundException("User with id " + id + "not found"));
       existingUser.setUsername(updatedUser.getUsername());
       userRepository.save(existingUser);
       return new ApiResponseDTO("User updated successfully", true);
    }


    @Transactional
    @Override
    public ApiResponseDTO logoutService(TokenRequestDto logoutRequest) {
        RefreshTokens refreshToken = refreshTokenRepository.findByTokenAndAvailableTrue(logoutRequest.getRefreshToken())
            .orElseThrow(() -> new InvalidRefreshTokenException("Refresh token not found or invalid"));
        refreshTokenRepository.disableOldRefreshTokens(refreshToken.getUser().getId());
        return new ApiResponseDTO("User logged out successfully", true);

    }


}
