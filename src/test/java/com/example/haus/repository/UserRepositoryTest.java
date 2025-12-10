package com.example.haus.repository;

import com.example.haus.domain.entity.user.Role;
import com.example.haus.domain.entity.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void findByUsernameAndIsDeletedFalse_shouldReturnUser() {
        User user = User.builder()
                .username("user@mail.com")
                .password("pass")
                .email("user@mail.com")
                .role(Role.USER)
                .isDeleted(false)
                .build();
        userRepository.save(user);

        assertThat(userRepository.findByUsernameAndIsDeletedFalse("user@mail.com")).isPresent();
    }

    @Test
    void existsByEmail_shouldRespectDeleted() {
        User user = User.builder()
                .username("user2")
                .password("pass")
                .email("user2@mail.com")
                .role(Role.USER)
                .isDeleted(false)
                .build();
        userRepository.save(user);

        assertThat(userRepository.existsUserByEmailAndIsDeletedFalse("user2@mail.com")).isTrue();
    }
}
