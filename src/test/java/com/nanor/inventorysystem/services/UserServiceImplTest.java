package com.nanor.inventorysystem.services;


import com.nanor.inventorysystem.dtos.user.*;
import com.nanor.inventorysystem.entities.RefreshTokens;
import com.nanor.inventorysystem.entities.UserEntity;
import com.nanor.inventorysystem.exceptions.InvalidCredentialsException;
import com.nanor.inventorysystem.exceptions.InvalidRefreshTokenException;
import com.nanor.inventorysystem.exceptions.ResourceNotFoundException;
import com.nanor.inventorysystem.mapper.RefreshTokenMapper;
import com.nanor.inventorysystem.dtos.user.TokenDto.TokenResponseDto;
import com.nanor.inventorysystem.dtos.user.TokenDto.TokenRequestDto;
import com.nanor.inventorysystem.mapper.UserMapper;
import com.nanor.inventorysystem.repositories.RefreshTokenRepository;
import com.nanor.inventorysystem.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;


import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserMapper userMapper;

    @Mock
    private JwtService jwtService;

    @Mock
    private RefreshTokens refreshTokens;

    @Mock
    private RefreshTokenMapper refreshTokenMapper;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @BeforeEach
    void setUp()
    {
        MockitoAnnotations.openMocks(this);
    }


    @Test
    void shouldRegisterUserSuccessfully() {
        UserRegisterDto userDto = new UserRegisterDto();
        userDto.setUsername("Bright");
        userDto.setEmail("bright@gmail.com");
        userDto.setPassword("brightpassword");


        UserEntity mappedEntity = new UserEntity();
        mappedEntity.setUsername("Alice");
        mappedEntity.setEmail("alice@example.com");
        mappedEntity.setPassword("alice password");

        when(userMapper.toEntity(userDto)).thenReturn(mappedEntity);
        when(passwordEncoder.encode(mappedEntity.getPassword())).thenReturn("encodedPassword");
        when(userRepository.save(any(UserEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RegisterResponseDto responseDto = new RegisterResponseDto("Alice", "alice@example.com");
        when(userMapper.toResponseDto(mappedEntity)).thenReturn(responseDto);

        // ACT
        RegisterResponseDto registeredUser = userService.registerUserService(userDto);

        //ASSERT
        assertNotNull(registeredUser);
        assertEquals("Alice", registeredUser.getUsername());
        assertEquals("alice@example.com", registeredUser.getEmail());

        verify(passwordEncoder, times(1)).encode("alice password");
        verify(userRepository, times(1)).save(any(UserEntity.class));
    }



    @Test
    void shouldLoginUserWithEmailAndPassword(){
        LoginWithEmailAndPasswordDto loginDto = new LoginWithEmailAndPasswordDto();
        loginDto.setEmail("bright@example.com");
        loginDto.setPassword("plainPassword");

        UserEntity existingUser = new UserEntity();
        existingUser.setId(UUID.randomUUID());
        existingUser.setUsername("Bright");
        existingUser.setEmail("bright@example.com");
        existingUser.setPassword("encodedPassword");

        RefreshTokens mockRefreshToken = new RefreshTokens();
        mockRefreshToken.setToken("mockRefreshToken");

       when(userRepository.findByEmail(loginDto.getEmail())).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches(loginDto.getPassword(),existingUser.getPassword())).thenReturn(true);
        when(jwtService.generateTokenFromUser(existingUser)).thenReturn("mockAccessToken");
        when(refreshTokenMapper.toRefreshTokenEntity(existingUser)).thenReturn(mockRefreshToken);
        when(refreshTokenRepository.save(any(RefreshTokens.class))).thenReturn(mockRefreshToken);

        TokenResponseDto loggedInUser = userService.loginWithEmailAndPasswordService(loginDto);

        assertNotNull(loggedInUser);
        assertEquals("mockAccessToken", loggedInUser.getAccessToken());
        assertEquals("mockRefreshToken", loggedInUser.getRefreshToken());

        verify(userRepository, times(1)).findByEmail("bright@example.com");
        verify(passwordEncoder, times(1)).matches("plainPassword", "encodedPassword");
    }


    @Test
    void shouldThrowExceptionWhenEmailIsInvalid() {

        LoginWithEmailAndPasswordDto loginRequest = new LoginWithEmailAndPasswordDto();
        loginRequest.setEmail("unknown@example.com");
        loginRequest.setPassword("password123");

        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());


        assertThrows(InvalidCredentialsException.class, () ->
                userService.loginWithEmailAndPasswordService(loginRequest));


        verify(userRepository, times(1)).findByEmail("unknown@example.com");
        verify(passwordEncoder, times(0)).matches(anyString(), anyString());
        verify(jwtService, times(0)).generateTokenFromUser(any());
        verify(refreshTokenRepository, times(0)).disableOldRefreshTokens(any());
        verify(refreshTokenRepository, times(0)).save(any());
    }


    @Test
    void shouldThrowExceptionWhenPasswordIsInvalid() {
        // Arrange
        LoginWithEmailAndPasswordDto loginRequest = new LoginWithEmailAndPasswordDto();
        loginRequest.setEmail("bright@example.com");
        loginRequest.setPassword("wrongPassword");

        UserEntity user = new UserEntity();
        user.setId(UUID.randomUUID());
        user.setEmail("bright@example.com");
        user.setPassword("encodedPassword");

        when(userRepository.findByEmail("bright@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("wrongPassword", "encodedPassword"))
                .thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () ->
                userService.loginWithEmailAndPasswordService(loginRequest));

        verify(userRepository, times(1)).findByEmail("bright@example.com");
        verify(passwordEncoder, times(1)).matches("wrongPassword", "encodedPassword");
        verify(jwtService, times(0)).generateTokenFromUser(any());
        verify(refreshTokenRepository, times(0)).disableOldRefreshTokens(any());
        verify(refreshTokenRepository, times(0)).save(any());
    }




    @Test
    void shouldLoginWithValidRefreshToken() {
        TokenRequestDto requestToken = new TokenRequestDto("validRefreshToken");

        UserEntity user = new UserEntity();
        user.setId(UUID.randomUUID());
        user.setUsername("Alice");
        user.setEmail("alice@example.com");

        RefreshTokens existingRefreshToken = new RefreshTokens();
        existingRefreshToken.setToken("validRefreshToken");
        existingRefreshToken.setAvailable(true);
        existingRefreshToken.setUser(user);
        existingRefreshToken.setExpiresAt(Instant.now().plusSeconds(3600));

        RefreshTokens newRefreshToken = new RefreshTokens();
        newRefreshToken.setToken("newRefreshToken");

        when(refreshTokenRepository.findByTokenAndAvailableTrue(requestToken.getRefreshToken())).thenReturn(Optional.of(existingRefreshToken));
        when(jwtService.generateTokenFromUser(user)).thenReturn("newAccessToken");
        when(refreshTokenMapper.toRefreshTokenEntity(user)).thenReturn(newRefreshToken);
        when(refreshTokenRepository.save(any(RefreshTokens.class))).thenReturn(newRefreshToken);

        TokenResponseDto response = userService.loginWithRefreshTokenService(requestToken);

        assertNotNull(response);
        assertEquals("newAccessToken", response.getAccessToken());
        assertEquals("newRefreshToken", response.getRefreshToken());

        verify(refreshTokenRepository, times(1)).findByTokenAndAvailableTrue("validRefreshToken");
        verify(jwtService, times(1)).generateTokenFromUser(user);
        verify(refreshTokenRepository, times(1)).disableOldRefreshTokens(user.getId());
        verify(refreshTokenRepository, times(1)).save(newRefreshToken);

    }

    @Test
    void shouldThrowExceptionForExpiredRefreshToken() {
        TokenRequestDto requestToken = new TokenRequestDto("expiredRefreshToken");

        UserEntity user = new UserEntity();
        user.setId(UUID.randomUUID());

        RefreshTokens expiredToken = new RefreshTokens();
        expiredToken.setToken("expiredToken");
        expiredToken.setAvailable(true);
        expiredToken.setUser(user);
        expiredToken.setExpiresAt(Instant.now().minusSeconds(3600)); // already expired

        when(refreshTokenRepository.findByTokenAndAvailableTrue(requestToken.getRefreshToken()))
                .thenReturn(Optional.of(expiredToken));

        assertThrows(InvalidRefreshTokenException.class, () -> userService.loginWithRefreshTokenService(requestToken));

        verify(refreshTokenRepository, times(1)).findByTokenAndAvailableTrue(requestToken.getRefreshToken());
        verify(refreshTokenRepository, times(0)).save(any());
        verify(jwtService, times(0)).generateTokenFromUser(any());

    }

    @Test
    void shouldThrowExceptionForInvalidRefreshToken() {

        TokenRequestDto requestToken = new TokenRequestDto("invalidRefreshToken");
        when(refreshTokenRepository.findByTokenAndAvailableTrue(requestToken.getRefreshToken())).thenReturn(Optional.empty());

        assertThrows(InvalidRefreshTokenException.class, () -> userService.loginWithRefreshTokenService(requestToken));

        verify(refreshTokenRepository, times(1)).findByTokenAndAvailableTrue("invalidRefreshToken");
        verify(refreshTokenRepository, times(0)).save(any());
        verify(jwtService, times(0)).generateTokenFromUser(any());

    }

    @Test
    void shouldUpdateUserSuccessfully() {
        UUID userId = UUID.randomUUID();
        UserUpdateRequestDto updateDto = new UserUpdateRequestDto();
        updateDto.setUsername("NewName");

        UserEntity existingUser = new UserEntity();
        existingUser.setId(userId);
        existingUser.setUsername("OldName");

        when(userRepository.findById(userId)).thenReturn(Optional.of(existingUser));

        userService.updateUserService(userId, updateDto);

        assertEquals("NewName", existingUser.getUsername());
        verify(userRepository, times(1)).findById(userId);
        verify(userRepository, times(1)).save(existingUser);
    }

    @Test
    void shouldThrowExceptionForResourceNotFound() {
        UUID userId = UUID.randomUUID();
        UserUpdateRequestDto updateDto = new UserUpdateRequestDto();
        updateDto.setUsername("Phillip");

        when(userRepository.findById(userId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> userService.updateUserService(userId, updateDto));

        verify(userRepository, times(1)).findById(userId);
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldLogoutSuccessfully() {
        TokenRequestDto requestToken = new TokenRequestDto("validRefreshToken");

        UserEntity user = new UserEntity();
        user.setId(UUID.randomUUID());

        RefreshTokens refreshToken = new RefreshTokens();
        refreshToken.setToken(requestToken.getRefreshToken());
        refreshToken.setAvailable(true);
        refreshToken.setUser(user);

        when(refreshTokenRepository.findByTokenAndAvailableTrue(requestToken.getRefreshToken()))
                .thenReturn(Optional.of(refreshToken));

        ApiResponseDTO response = userService.logoutService(requestToken);

        assertNotNull(response);
        assertTrue(response.getStatus());
        assertEquals("User logged out successfully", response.getMessage());

        verify(refreshTokenRepository, times(1)).findByTokenAndAvailableTrue("validRefreshToken");
        verify(refreshTokenRepository, times(1)).disableOldRefreshTokens(user.getId());
    }


    @Test
    void shouldThrowExceptionWhenRefreshTokenIsInvalid() {
        TokenRequestDto requestToken = new TokenRequestDto("invalidRefreshToken");

        when(refreshTokenRepository.findByTokenAndAvailableTrue(requestToken.getRefreshToken())).thenReturn(Optional.empty());

        assertThrows(InvalidRefreshTokenException.class, () -> userService.logoutService(requestToken));

        verify(refreshTokenRepository, times(1)).findByTokenAndAvailableTrue("invalidRefreshToken");
        verify(refreshTokenRepository, times(0)).disableOldRefreshTokens(any());
    }


}
