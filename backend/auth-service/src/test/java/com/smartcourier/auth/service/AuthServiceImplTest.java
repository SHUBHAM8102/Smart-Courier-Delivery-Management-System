package com.smartcourier.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.smartcourier.auth.dto.LoginRequest;
import com.smartcourier.auth.dto.SignupRequest;
import com.smartcourier.auth.entity.Role;
import com.smartcourier.auth.entity.User;
import com.smartcourier.auth.exception.ApiException;
import com.smartcourier.auth.mapper.UserMapper;
import com.smartcourier.auth.repository.UserRepository;
import com.smartcourier.auth.security.JwtService;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtService jwtService;

    private PasswordEncoder passwordEncoder;
    private UserMapper userMapper;
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        passwordEncoder = new BCryptPasswordEncoder();
        userMapper = Mappers.getMapper(UserMapper.class);
        authService = new AuthServiceImpl(userRepository, passwordEncoder, jwtService, userMapper);
    }

    @Test
    void signupShouldCreateUser() {
        SignupRequest request = new SignupRequest("Jane Doe", "jane@example.com", "Secret@123");
        User savedUser = User.builder()
                .id("u1")
                .fullName("Jane Doe")
                .email("jane@example.com")
                .password("encoded")
                .role(Role.CUSTOMER)
                .active(true)
                .createdAt(LocalDateTime.now())
                .build();

        when(userRepository.findByEmailIgnoreCase("jane@example.com")).thenReturn(Optional.empty());
        when(userRepository.saveAndFlush(any(User.class))).thenReturn(savedUser);
        when(jwtService.generateToken(savedUser)).thenReturn("token");

        assertThat(authService.signup(request).accessToken()).isEqualTo("token");
    }

    @Test
    void loginShouldRejectWrongPassword() {
        User user = User.builder()
                .id("u1")
                .fullName("Jane Doe")
                .email("jane@example.com")
                .password(passwordEncoder.encode("Correct@123"))
                .role(Role.CUSTOMER)
                .active(true)
                .build();

        when(userRepository.findByEmailIgnoreCase("jane@example.com")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> authService.login(new LoginRequest("jane@example.com", "bad-pass")))
                .isInstanceOf(ApiException.class);
    }
}
