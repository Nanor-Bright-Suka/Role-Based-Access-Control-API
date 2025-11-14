package com.nanor.inventorysystem.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nanor.inventorysystem.dtos.user.ApiResponseDTO;
import com.nanor.inventorysystem.dtos.user.LoginWithEmailAndPasswordDto;
import com.nanor.inventorysystem.dtos.user.RegisterResponseDto;
import com.nanor.inventorysystem.dtos.user.UserRegisterDto;
import com.nanor.inventorysystem.services.CustomUserDetailsService;
import com.nanor.inventorysystem.services.JwtService;
import com.nanor.inventorysystem.services.UserService;
import com.nanor.inventorysystem.dtos.user.TokenDto.TokenResponseDto;
import com.nanor.inventorysystem.dtos.user.TokenDto.TokenRequestDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.HandlerExceptionResolver;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;



@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private HandlerExceptionResolver handlerExceptionResolver;

    @Test
    void shouldRegisterUser() throws Exception {

        UserRegisterDto newUser = new UserRegisterDto();
        newUser.setUsername("John");
        newUser.setPassword("john password");
        newUser.setEmail("john@example.com");

        RegisterResponseDto response = new RegisterResponseDto("John", "john@example.com");
        when(userService.registerUserService(any(UserRegisterDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("New user John with email john@example.com has been registered successfully"))
                .andExpect(jsonPath("$.username").value("John"));

        verify(userService, times(1)).registerUserService(any(UserRegisterDto.class));

    }




    @Test
    void shouldLoginUser() throws Exception {

        LoginWithEmailAndPasswordDto loggedInUser = new LoginWithEmailAndPasswordDto();
        loggedInUser.setEmail("john@example.com");
        loggedInUser.setPassword("john password");

        TokenResponseDto response = new TokenResponseDto("mockAccessToken", "mockRefreshToken");
        when(userService.loginWithEmailAndPasswordService(any(LoginWithEmailAndPasswordDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loggedInUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("mockAccessToken"))
                .andExpect(jsonPath("$.refreshToken").value("mockRefreshToken"));

        verify(userService, times(1)).loginWithEmailAndPasswordService(any(LoginWithEmailAndPasswordDto.class));

    }



    @Test
    void shouldRefreshToken() throws Exception {

        TokenRequestDto requestDto = new TokenRequestDto("refresh-token");

        TokenResponseDto responseDto = new TokenResponseDto("new-access-token", "new-refresh-token");

        when(userService.loginWithRefreshTokenService(any(TokenRequestDto.class)))
                .thenReturn(responseDto);

        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("new-access-token"))
                .andExpect(jsonPath("$.refreshToken").value("new-refresh-token"));

        verify(userService, times(1)).loginWithRefreshTokenService(any(TokenRequestDto.class));
    }


    @Test
    void shouldLogoutUser() throws Exception {
        TokenRequestDto logoutRequest = new TokenRequestDto("refresh-token");

        ApiResponseDTO response = new ApiResponseDTO("Logged out successfully", true);

        when(userService.logoutService(any(TokenRequestDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(logoutRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Logged out successfully"))
                .andExpect(jsonPath("$.status").value(true));

        verify(userService, times(1)).logoutService(any(TokenRequestDto.class));
    }


}
