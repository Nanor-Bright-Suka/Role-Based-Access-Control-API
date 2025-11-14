package com.nanor.inventorysystem.repositories;


import com.nanor.inventorysystem.entities.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;


import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
public class UserRepositoryTest
{

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp()
    {
        UserEntity user1 = new UserEntity();
        user1.setUsername("Alice Smith");
        user1.setEmail("alicesmith@gmail.com");
        user1.setPassword("alicesmithpassword");
        userRepository.save(user1);
    }


    @Test
    public void shouldReturnUserWhenUserExists()
    {
        Optional<UserEntity> foundUser =  userRepository.findByEmail("alicesmith@gmail.com");
        assertTrue(foundUser.isPresent(), "User should be found by email");
        assertThat(foundUser.get().getUsername()).isEqualTo("Alice Smith");
    }


    @Test
    public void shouldReturnEmptyWhenNoUserFound()
    {
        Optional<UserEntity> foundUser =  userRepository.findByEmail("nanor@gmail.com");
        assertTrue(foundUser.isEmpty(), "No user should be found for a non-existent email");
    }

}
