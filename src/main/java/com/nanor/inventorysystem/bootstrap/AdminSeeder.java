package com.nanor.inventorysystem.bootstrap;

import com.nanor.inventorysystem.dtos.user.UserRegisterDto;
import com.nanor.inventorysystem.entities.Roles;
import com.nanor.inventorysystem.entities.UserEntity;
import com.nanor.inventorysystem.enums.RoleEnum;
import com.nanor.inventorysystem.repositories.RoleRepository;
import com.nanor.inventorysystem.repositories.UserRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;

@Component
@Order(2)
public class AdminSeeder{

    private final RoleRepository roleRepository;
    private final UserRepository  userRepository;
    private final PasswordEncoder passwordEncoder;


    public AdminSeeder(
            RoleRepository roleRepository,
            UserRepository  userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }



    @EventListener(ApplicationReadyEvent.class)
    private void createOwnerAdministrator() {
        UserRegisterDto userDto = new UserRegisterDto();
        userDto.setUsername("Nanor Bright");
        userDto.setEmail("bright@email.com");
        userDto.setPassword("123456password");
        Optional<Roles> optionalRole = roleRepository.findByName(RoleEnum.ADMIN);
        if(optionalRole.isEmpty()) return;
        Optional<UserEntity> optionalUser = userRepository.findByEmail(userDto.getEmail());
        if(optionalUser.isPresent()) return;

        var user = new UserEntity();
                user.setUsername(userDto.getUsername());
                user.setEmail(userDto.getEmail());
                user.setPassword(passwordEncoder.encode(userDto.getPassword()));
                user.setRoles(Set.of(optionalRole.get()));

        userRepository.save(user);
    }



}
