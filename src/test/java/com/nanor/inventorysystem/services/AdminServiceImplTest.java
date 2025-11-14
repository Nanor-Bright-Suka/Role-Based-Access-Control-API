package com.nanor.inventorysystem.services;


import com.nanor.inventorysystem.dtos.user.ApiResponseDTO;
import com.nanor.inventorysystem.dtos.user.UserInformationDto;
import com.nanor.inventorysystem.entities.RefreshTokens;
import com.nanor.inventorysystem.entities.Roles;
import com.nanor.inventorysystem.entities.UserEntity;
import com.nanor.inventorysystem.enums.RoleEnum;
import com.nanor.inventorysystem.exceptions.UserNotFoundException;
import com.nanor.inventorysystem.mapper.RefreshTokenMapper;
import com.nanor.inventorysystem.mapper.UserMapper;
import com.nanor.inventorysystem.repositories.RefreshTokenRepository;
import com.nanor.inventorysystem.repositories.RoleRepository;
import com.nanor.inventorysystem.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


public class AdminServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @InjectMocks
    private AdminServiceImpl adminServiceImpl;

    @BeforeEach
    void setUp()
    {
        MockitoAnnotations.openMocks(this);
    }

    private UserEntity createMockUserEntity(String username, String email, String password) {
        UserEntity user = new UserEntity();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(password);
        return user;
    }



    @Test
    void shouldReturnAllUsersSuccessfully() {
        // Arrange - mock users
        UserEntity user1 = createMockUserEntity("John Doe", "johndoe@gmail.com", "password123");
        UserEntity user2 = createMockUserEntity("Jane Smith", "janesmith@gmail.com", "password456");

        when(userRepository.findAll()).thenReturn(List.of(user1, user2));

        // Act
        List<UserInformationDto> allUsers = adminServiceImpl.getAllUserService();

        // Assert
        assertNotNull(allUsers);
        assertEquals(2, allUsers.size());
        assertEquals("John Doe", allUsers.get(0).getUsername());
        assertEquals("Jane Smith", allUsers.get(1).getUsername());
        assertEquals("johndoe@gmail.com", allUsers.get(0).getEmail());
        assertEquals("janesmith@gmail.com", allUsers.get(1).getEmail());

        verify(userRepository, times(1)).findAll();
    }


    @Test
    void shouldThrowExceptionWhenNoUsersFound() {
        // Arrange
        when(userRepository.findAll()).thenReturn(Collections.emptyList());

        // Act & Assert
        assertThrows(UserNotFoundException.class, () -> adminServiceImpl.getAllUserService());

        verify(userRepository, times(1)).findAll();
    }


    @Test
    void shouldAssignRoleToUserSuccessfully() {
        // Arrange
        UUID userId = UUID.randomUUID();
        Roles role = new Roles();
        role.setName(RoleEnum.HR);

        UserEntity user = new UserEntity();
        user.setId(userId);
        user.setUsername("Alice");
        user.setRoles(new HashSet<>()); // no roles initially

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(roleRepository.findByName(RoleEnum.HR)).thenReturn(Optional.of(role));

        // Act
        ApiResponseDTO response = adminServiceImpl.assignRoleToUser(userId, "HR");

        // Assert
        assertNotNull(response);
        assertTrue(response.getStatus());
        assertEquals("Role assigned Successfully", response.getMessage());
        assertTrue(user.getRoles().contains(role));

        verify(userRepository, times(1)).findById(userId);
        verify(roleRepository, times(1)).findByName(RoleEnum.HR);
        verify(userRepository, times(1)).save(user);

    }


    @Test
    void shouldThrowExceptionWhenUserNotFound() {
        // Arrange
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(UserNotFoundException.class, () -> adminServiceImpl.assignRoleToUser(userId, "HR"));

        verify(userRepository, times(1)).findById(userId);
        verify(roleRepository, times(0)).findByName(any());
        verify(userRepository, times(0)).save(any());

    }


    @Test
    void shouldThrowExceptionWhenRoleNotFound() {
        // Arrange
        UUID userId = UUID.randomUUID();
        UserEntity user = new UserEntity();
        user.setId(userId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(roleRepository.findByName(RoleEnum.HR)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(UserNotFoundException.class, () -> adminServiceImpl.assignRoleToUser(userId, "HR"));

        verify(userRepository, times(1)).findById(userId);
        verify(roleRepository, times(1)).findByName(RoleEnum.HR);
        verify(userRepository, times(0)).save(any());


    }


    @Test
    void shouldDeleteUserSuccessfully() {
        // Arrange
        UUID userId = UUID.randomUUID();

        Roles role1 = new Roles();
        role1.setUsers(new HashSet<>());

        Roles role2 = new Roles();
        role2.setUsers(new HashSet<>());

        UserEntity user = new UserEntity();
        user.setId(userId);
        user.setRoles(new HashSet<>(Set.of(role1, role2)));

        // Add user to roles' user sets to simulate bi-directional relationship
        role1.getUsers().add(user);
        role2.getUsers().add(user);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act
        ApiResponseDTO response = adminServiceImpl.deleteUser(userId);

        // Assert
        assertNotNull(response);
        assertTrue(response.getStatus());
        assertEquals("User deleted successfully", response.getMessage());

        // Verify repository interactions
        verify(userRepository, times(1)).findById(userId);
        verify(refreshTokenRepository, times(1)).deleteAllByUser(user);
        verify(userRepository, times(1)).delete(user);

        // Verify roles are cleared
        assertTrue(user.getRoles().isEmpty());
        assertFalse(role1.getUsers().contains(user));
        assertFalse(role2.getUsers().contains(user));
    }


}
