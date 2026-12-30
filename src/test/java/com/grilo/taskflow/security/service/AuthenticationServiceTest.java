package com.grilo.taskflow.security.service;

import com.grilo.taskflow.exception.EmailAlreadyExistsException;
import com.grilo.taskflow.security.dtos.LoginRequestDto;
import com.grilo.taskflow.security.dtos.RegisterRequestDto;
import com.grilo.taskflow.security.dtos.TokenResponseDto;
import com.grilo.taskflow.user.entity.RolesEntity;
import com.grilo.taskflow.user.entity.User;
import com.grilo.taskflow.user.repository.RolesRepository;
import com.grilo.taskflow.user.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private TokenProvider tokenProvider;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RolesRepository rolesRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthenticationService authenticationService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(authenticationService, "expiration", 3600000L);
    }

    private Authentication createAuthentication() {

        UserDetails user = org.springframework.security.core.userdetails.User
                .withUsername("test")
                .password("password")
                .authorities("ROLE_USER")
                .build();

        return new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
    }

    @Test
    void shouldRegisterUserSuccessfully() {

        RegisterRequestDto request =
                new RegisterRequestDto("test", "test@gmail.com", "1234");

        RolesEntity role = new RolesEntity();
        role.setId(1L);
        role.setName("ROLE_USER");

        when(userRepository.findByEmail(request.email())).thenReturn(Optional.empty());

        when(rolesRepository.findByName("ROLE_USER")).thenReturn(Optional.of(role));

        when(passwordEncoder.encode(request.password())).thenReturn("encoded-password");

        authenticationService.register(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(captor.capture());

        User savedUser = captor.getValue();

        assertEquals("test", savedUser.getName());
        assertEquals("test@gmail.com", savedUser.getEmail());
        assertEquals("encoded-password", savedUser.getPassword());
        assertTrue(savedUser.getRoles().contains(role));

        verify(userRepository).findByEmail(request.email());
        verify(rolesRepository).findByName("ROLE_USER");
        verify(passwordEncoder).encode(request.password());
    }

    @Test
    void shouldCreateDefaultRoleWhenRoleDoesNotExist() {

        RegisterRequestDto request =
                new RegisterRequestDto("test", "test@gmail.com", "1234");

        when(userRepository.findByEmail(request.email())).thenReturn(Optional.empty());

        when(rolesRepository.findByName("ROLE_USER")).thenReturn(Optional.empty());

        when(rolesRepository.save(any(RolesEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(passwordEncoder.encode(request.password())).thenReturn("encoded-password");

        authenticationService.register(request);

        ArgumentCaptor<RolesEntity> captor = ArgumentCaptor.forClass(RolesEntity.class);

        verify(rolesRepository).save(captor.capture());

        RolesEntity savedRole = captor.getValue();

        assertEquals("ROLE_USER", savedRole.getName());
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {

        RegisterRequestDto request =
                new RegisterRequestDto("test", "test@gmail.com", "1234");

        User existingUser = new User();
        existingUser.setEmail(request.email());

        when(userRepository.findByEmail(request.email())).thenReturn(Optional.of(existingUser));

        assertThrows(EmailAlreadyExistsException.class, () -> authenticationService.register(request));

        verify(userRepository).findByEmail(request.email());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldLoginSuccessfully() {

        LoginRequestDto request =
                new LoginRequestDto("test", "1234");

        Authentication authentication = createAuthentication();

        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);

        when(tokenProvider.generateToken(authentication)).thenReturn("fake-jwt-token");

        TokenResponseDto result = authenticationService.login(request);

        assertNotNull(result);
        assertEquals("fake-jwt-token", result.token());
        assertEquals(3600000L, result.expiresIn());

        verify(authenticationManager).authenticate(any(Authentication.class));
        verify(tokenProvider).generateToken(authentication);
    }

    @Test
    void shouldThrowExceptionWhenCredentialsAreInvalid() {

        LoginRequestDto request =
                new LoginRequestDto("test", "wrong-password");

        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("Invalid credentials."));

        assertThrows(BadCredentialsException.class, () -> authenticationService.login(request));

        verify(authenticationManager).authenticate(any(Authentication.class));

        verify(tokenProvider, never()).generateToken(any(Authentication.class));
    }
}