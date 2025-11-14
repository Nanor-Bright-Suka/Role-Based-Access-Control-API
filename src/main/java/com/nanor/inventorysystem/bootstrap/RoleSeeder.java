package com.nanor.inventorysystem.bootstrap;

import com.nanor.inventorysystem.entities.Roles;
import com.nanor.inventorysystem.enums.RoleEnum;
import com.nanor.inventorysystem.repositories.RoleRepository;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;


@Component
@Order(1)
public class RoleSeeder  {
    private final RoleRepository roleRepository;


    public RoleSeeder(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }


    @EventListener(ApplicationReadyEvent.class)
    private void loadRoles() {
        RoleEnum[] roleNames = new RoleEnum[]{RoleEnum.EMPLOYEE, RoleEnum.ADMIN, RoleEnum.HR, RoleEnum.USER};
        Map<RoleEnum, String> roleDescriptionMap = Map.of(
                RoleEnum.EMPLOYEE, "Can login into the system",
                RoleEnum.ADMIN, "Have all the permissions over the system",
                RoleEnum.HR, "Can access most endpoints but limited",
                RoleEnum.USER, "This is a common user"
        );

        Arrays.stream(roleNames).forEach((roleName) -> {
            Optional<Roles> optionalRole = roleRepository.findByName(roleName);
            optionalRole.ifPresentOrElse(System.out::println, () -> {
                Roles roleToCreate = new Roles();

                roleToCreate.setName(roleName);
                roleToCreate.setDescription(roleDescriptionMap.get(roleName));

                roleRepository.save(roleToCreate);
            });
        });
    }

}

