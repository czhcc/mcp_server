package com.trs.repository;

import com.trs.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 用户数据访问层测试
 *
 * @author czh
 * @since 2026-08-10
 */
@DataJpaTest
@ActiveProfiles("test")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldSaveAndFindUser() {
        User user = User.builder()
                .username("testuser")
                .password("password123")
                .email("test@example.com")
                .nickname("Test User")
                .enabled(true)
                .build();

        User savedUser = userRepository.save(user);

        assertThat(savedUser.getId()).isNotNull();
        assertThat(savedUser.getUsername()).isEqualTo("testuser");
    }

    @Test
    void shouldFindByUsername() {
        User user = User.builder()
                .username("finduser")
                .password("password123")
                .enabled(true)
                .build();
        userRepository.save(user);

        Optional<User> found = userRepository.findByUsername("finduser");

        assertThat(found).isPresent();
        assertThat(found.get().getUsername()).isEqualTo("finduser");
    }

    @Test
    void shouldCheckExistenceByUsername() {
        User user = User.builder()
                .username("existuser")
                .password("password123")
                .enabled(true)
                .build();
        userRepository.save(user);

        assertThat(userRepository.existsByUsername("existuser")).isTrue();
        assertThat(userRepository.existsByUsername("nonexistent")).isFalse();
    }
}
