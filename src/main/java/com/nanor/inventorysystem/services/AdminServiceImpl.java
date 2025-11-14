package com.nanor.inventorysystem.services;

import com.nanor.inventorysystem.dtos.user.ApiResponseDTO;
import com.nanor.inventorysystem.dtos.user.UserInformationDto;
import com.nanor.inventorysystem.entities.Roles;
import com.nanor.inventorysystem.entities.UserEntity;
import com.nanor.inventorysystem.enums.RoleEnum;
import com.nanor.inventorysystem.exceptions.UserNotFoundException;
import com.nanor.inventorysystem.repositories.RefreshTokenRepository;
import com.nanor.inventorysystem.repositories.RoleRepository;
import com.nanor.inventorysystem.repositories.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    public AdminServiceImpl(UserRepository userRepository,RoleRepository roleRepository, RefreshTokenRepository refreshTokenRepository){
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Transactional
    @Override
    public List<UserInformationDto> getAllUserService()
    {
        List<UserEntity> users = userRepository.findAll();
        if (users.isEmpty()) {
            throw new UserNotFoundException("No users found in the system");
        }
        return users.stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }

    private UserInformationDto mapToDTO(UserEntity user) {
        UserInformationDto dto = new UserInformationDto();
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setRoles(
                user.getRoles().stream()
                        .map(r -> r.getName().name())
                        .collect(Collectors.toSet())
        );
        return dto;
    }


    @Transactional
    @Override
    public ApiResponseDTO assignRoleToUser(UUID userId, String roleName) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        Roles role = roleRepository.findByName(RoleEnum.valueOf(roleName))
                .orElseThrow(() -> new UserNotFoundException("Role not found"));
        if (!user.getRoles().contains(role)) {
            user.getRoles().add(role);
            userRepository.save(user);
        }
        return new ApiResponseDTO("Role assigned Successfully", true);
    }

    @Transactional
    @Override
    public ApiResponseDTO deleteUser(UUID userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        user.getRoles().forEach(role -> role.getUsers().remove(user));
        user.getRoles().clear();
        refreshTokenRepository.deleteAllByUser(user);
        userRepository.delete(user);
        return new ApiResponseDTO("User deleted successfully", true);
    }


}
