package com.nanor.inventorysystem.mapper;

import com.nanor.inventorysystem.dtos.user.RegisterResponseDto;
import com.nanor.inventorysystem.dtos.user.UserRegisterDto;
import com.nanor.inventorysystem.entities.UserEntity;
import org.springframework.stereotype.Component;


@Component
public  class UserMapper {

    public  UserEntity toEntity(UserRegisterDto dto){
        UserEntity user = new UserEntity();
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword());
        user.setEmail(dto.getEmail());
        return user;
    }

    public RegisterResponseDto toResponseDto(UserEntity user){
        return new RegisterResponseDto(user.getUsername(), user.getEmail());
    }


}

