package com.nanor.inventorysystem.services;

import com.nanor.inventorysystem.dtos.user.ApiResponseDTO;
import com.nanor.inventorysystem.dtos.user.UserInformationDto;

import java.util.List;
import java.util.UUID;

public interface AdminService {
    List<UserInformationDto> getAllUserService();
    ApiResponseDTO assignRoleToUser(UUID userId, String roleName);
    ApiResponseDTO deleteUser(UUID userId);
}
