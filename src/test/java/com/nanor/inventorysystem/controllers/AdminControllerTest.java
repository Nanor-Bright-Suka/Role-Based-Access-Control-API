package com.nanor.inventorysystem.controllers;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.nanor.inventorysystem.dtos.user.ApiResponseDTO;
import com.nanor.inventorysystem.dtos.user.RoleAssignmentDTO;
import com.nanor.inventorysystem.dtos.user.UserInformationDto;
import com.nanor.inventorysystem.services.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.HandlerExceptionResolver;


@WebMvcTest(AdminController.class)
@AutoConfigureMockMvc(addFilters = false)
public class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private HandlerExceptionResolver handlerExceptionResolver;

    @MockitoBean
    private AdminService adminService;

    @BeforeEach
    void setUp()
    {
        MockitoAnnotations.openMocks(this);
    }


    @Test
    void shouldReturnAllUsers() throws Exception {

        UserInformationDto user1 = new UserInformationDto();
        user1.setUsername("Jones");
        user1.setEmail("jones@gmail.com");
        UserInformationDto user2 = new UserInformationDto();
        user2.setUsername("Nanor");
        user2.setEmail("nanor@gmail.com");

        List<UserInformationDto> users = List.of(user1, user2);

        when(adminService.getAllUserService()).thenReturn(users);

        mockMvc.perform(get("/api/v1/admin/allUsers")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("Jones"))
                .andExpect(jsonPath("$[0].email").value("jones@gmail.com"))
                .andExpect(jsonPath("$[1].username").value("Nanor"))
                .andExpect(jsonPath("$[1].email").value("nanor@gmail.com"));

        verify(adminService, times(1)).getAllUserService();
    }




        @Test
        void shouldAssignRole() throws Exception {
            UUID userId = UUID.randomUUID();
            RoleAssignmentDTO requestDto = new RoleAssignmentDTO();
            requestDto.setRoleName("HR");

            ApiResponseDTO fakeResponse = new ApiResponseDTO("Role assigned successfully", true);

            when(adminService.assignRoleToUser(eq(userId), eq("HR")))
                    .thenReturn(fakeResponse);

            mockMvc.perform(put("/api/v1/admin/users/{userId}/roles", userId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(requestDto)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("Role assigned successfully"))
                    .andExpect(jsonPath("$.status").value(true));

            verify(adminService, times(1)).assignRoleToUser(userId, "HR");
        }


    @Test
    void testDeleteUser() throws Exception {
        UUID userId = UUID.randomUUID();

        ApiResponseDTO fakeResponse = new ApiResponseDTO("User deleted successfully", true);

        when(adminService.deleteUser(eq(userId))).thenReturn(fakeResponse);

        mockMvc.perform(delete("/api/v1/admin/users/{userId}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User deleted successfully"))
                .andExpect(jsonPath("$.status").value(true));

        verify(adminService, times(1)).deleteUser(userId);
    }



}
