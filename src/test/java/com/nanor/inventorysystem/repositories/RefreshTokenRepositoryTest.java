package com.nanor.inventorysystem.repositories;

import com.nanor.inventorysystem.entities.RefreshTokens;
import com.nanor.inventorysystem.entities.Roles;
import com.nanor.inventorysystem.entities.UserEntity;
import com.nanor.inventorysystem.enums.RoleEnum;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;


@DataJpaTest
public class RefreshTokenRepositoryTest {
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    private UserEntity user;
    private RefreshTokens token1;
    private RefreshTokens token2;

    @Autowired
    private EntityManager entityManager;


    @BeforeEach
    void setUp() {
        Roles roleHR = new Roles();
        roleHR.setName(RoleEnum.HR);
        roleHR.setDescription("Human Resources");
        roleRepository.save(roleHR);


        // Create user
        user = new UserEntity();
        user.setUsername("Alice");
        user.setEmail("alice@example.com");
        user.setPassword("password");
        user.getRoles().add(roleHR);
        userRepository.save(user);


        // Create two refresh tokens
        token1 = new RefreshTokens();
        token1.setToken("token123");
        token1.setAvailable(true);
        token1.setUser(user);

        token2 = new RefreshTokens();
        token2.setToken("token456");
        token2.setAvailable(true);
        token2.setUser(user);

        refreshTokenRepository.save(token1);
        refreshTokenRepository.save(token2);
        refreshTokenRepository.flush();
    }

    private void refreshEntities(Object... entities) {
        for (Object entity : entities) {
            entityManager.refresh(entity);
        }
    }

    @Test
    void shouldFindTokenByCodeAndAvailableTrue() {
        Optional<RefreshTokens> foundToken = refreshTokenRepository.findByTokenAndAvailableTrue("token123");
        assertTrue(foundToken.isPresent(), "Token must be present");
        assertThat(foundToken.get().getAvailable()).isTrue();
        assertThat(foundToken.get().getToken()).isEqualTo("token123");
    }

    @Test
    void shouldReturnEmptyIfTokenNotAvailable() {
        token1.setAvailable(false);
        refreshTokenRepository.save(token1);
        Optional<RefreshTokens> foundToken = refreshTokenRepository.findByTokenAndAvailableTrue("token123");
        assertTrue(foundToken.isEmpty());

    }

    @Test
    @Transactional
    void shouldDisableOldTokensForUser() {
        refreshTokenRepository.disableOldRefreshTokens(user.getId());
        refreshTokenRepository.flush();
        refreshEntities(token1, token2);

        Optional<RefreshTokens> tkn1 = refreshTokenRepository.findById(token1.getId());
        Optional<RefreshTokens> tkn2 = refreshTokenRepository.findById(token2.getId());

        assertTrue(tkn1.isPresent(), "Token 1 should exist in DB");
        assertTrue(tkn2.isPresent(), "Token 2 should exist in DB");

        RefreshTokens t1Updated = tkn1.get();
        RefreshTokens t2Updated = tkn2.get();

        assertThat(t1Updated.getAvailable()).isFalse();
        assertThat(t2Updated.getAvailable()).isFalse();

    }

    @Test
    void shouldDeleteAllTokensForUser() {
        refreshTokenRepository.deleteAllByUser(user);

        assertThat(refreshTokenRepository.findById(token1.getId())).isEmpty();
        assertThat(refreshTokenRepository.findById(token2.getId())).isEmpty();
    }
}


