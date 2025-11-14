package com.nanor.inventorysystem.repositories;


import com.nanor.inventorysystem.entities.Roles;
import com.nanor.inventorysystem.enums.RoleEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class RoleRepositoryTest {

    @Autowired
    private RoleRepository rolesRepository;

    @BeforeEach
    void setUp() {
        Roles roleHR = new Roles();
        roleHR.setName(RoleEnum.HR);
        roleHR.setDescription("For the hr");

        Roles roleAdmin = new Roles();
        roleAdmin.setName(RoleEnum.ADMIN);
        roleAdmin.setDescription("For the admin");

        rolesRepository.save(roleHR);
        rolesRepository.save(roleAdmin);
    }

    @Test
    void shouldReturnRoleWhenExists() {
        Optional<Roles> foundRole = rolesRepository.findByName(RoleEnum.HR);

        assertTrue(foundRole.isPresent(), "Role should be found by enum name");
        assertThat(foundRole.get().getName()).isEqualTo(RoleEnum.HR);
        assertThat(foundRole.get().getDescription()).isEqualTo("For the hr");
    }

    @Test
    void shouldReturnEmptyWhenRoleDoesNotExist() {
        Optional<Roles> foundRole = rolesRepository.findByName(RoleEnum.USER);
        assertTrue(foundRole.isEmpty(), "No role should be found for a non-existent enum");
    }
}
