package com.nanor.inventorysystem.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nanor.inventorysystem.dtos.user.*;
import com.nanor.inventorysystem.services.CustomUserDetailsService;
import com.nanor.inventorysystem.services.JwtService;
import com.nanor.inventorysystem.services.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
public class UserControllerTest {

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
    void shouldUpdateUser() throws Exception {

            UUID updateUserId = UUID.randomUUID();
        UserUpdateRequestDto updateUser = new UserUpdateRequestDto();
        updateUser.setUsername("UpdatedJohn");

        ApiResponseDTO response = new ApiResponseDTO("User updated successfully", true);
        when(userService.updateUserService(eq(updateUserId), any(UserUpdateRequestDto.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/updateUser/{id}", updateUserId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User updated successfully"))
                .andExpect(jsonPath("$.status").value(true));

        verify(userService, times(1)).updateUserService(eq(updateUserId), any(UserUpdateRequestDto.class));

    }

}
