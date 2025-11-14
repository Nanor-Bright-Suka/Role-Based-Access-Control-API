package com.nanor.inventorysystem.repositories;

import com.nanor.inventorysystem.entities.Roles;
import com.nanor.inventorysystem.enums.RoleEnum;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@EnableJpaRepositories
public interface RoleRepository extends CrudRepository<Roles, Long> {
    Optional<Roles> findByName(RoleEnum name);
}
