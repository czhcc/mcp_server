package com.trs.service.impl;

import com.trs.entity.User;
import com.trs.repository.UserRepository;
import com.trs.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
     * 用户服务实现类
     *
     * @author czh
     * @since 2026-08-10
     */
    @Service
    @RequiredArgsConstructor
    @Slf4j
    public class UserServiceImpl implements UserService {

        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;

        @Override
        public Optional<User> findByUsername(String username) {
            return userRepository.findByUsername(username);
        }

        @Override
        public boolean validatePassword(String username, String password) {
            return userRepository.findByUsername(username)
                    .map(user -> passwordEncoder.matches(password, user.getPassword()))
                    .orElse(false);
        }

        @Override
        @Transactional
        public User createDefaultUser() {
            if (userRepository.existsByUsername("admin")) {
                log.info("Default admin user already exists");
                return userRepository.findByUsername("admin").orElse(null);
            }

            User adminUser = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("123456"))
                    .nickname("Administrator")
                    .email("admin@mcp-platform.com")
                    .enabled(true)
                    .build();

            User savedUser = userRepository.save(adminUser);
            log.info("Default admin user created with ID: {}", savedUser.getId());
            return savedUser;
        }
    }
