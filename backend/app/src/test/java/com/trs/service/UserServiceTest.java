package com.trs.service;

import com.trs.entity.User;
import com.trs.repository.UserRepository;
import com.trs.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 用户服务测试
 *
 * @author czh
 * @since 2026-08-10
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("admin")
                .password("encoded_password")
                .nickname("Administrator")
                .email("admin@mcp-platform.com")
                .enabled(true)
                .build();
    }

    @Test
    void shouldFindUserByUsername() {
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(testUser));

        Optional<User> result = userService.findByUsername("admin");

        assertThat(result).isPresent();
        assertThat(result.get().getUsername()).isEqualTo("admin");
    }

    @Test
    void shouldValidatePassword() {
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches("123456", "encoded_password")).thenReturn(true);

        boolean isValid = userService.validatePassword("admin", "123456");

        assertThat(isValid).isTrue();
    }

    @Test
    void shouldCreateDefaultUser() {
        when(userRepository.existsByUsername("admin")).thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("encoded_password");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        User result = userService.createDefaultUser();

        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("admin");
        verify(userRepository).save(any(User.class));
    }
}
