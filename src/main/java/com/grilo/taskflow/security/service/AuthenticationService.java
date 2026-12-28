package com.grilo.taskflow.security.service;

import com.grilo.taskflow.exception.EmailAlreadyExistsException;
import com.grilo.taskflow.security.dtos.LoginRequestDto;
import com.grilo.taskflow.security.dtos.RegisterRequestDto;
import com.grilo.taskflow.security.dtos.TokenResponseDto;
import com.grilo.taskflow.user.entity.RolesEntity;
import com.grilo.taskflow.user.entity.User;
import com.grilo.taskflow.user.enums.RoleType;
import com.grilo.taskflow.user.repository.RolesRepository;
import com.grilo.taskflow.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository userRepository;
    private final RolesRepository rolesRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenProvider tokenProvider;
    private final AuthenticationManager authenticationManager;

    @Value("${jwt.expiration}")
    private Long expiration;

    @Transactional
    public void register(RegisterRequestDto request) {

        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new EmailAlreadyExistsException("User already registered with this email.");
        }

        RolesEntity role = rolesRepository.findByName(RoleType.ROLE_USER.name())
                .orElseGet(() -> rolesRepository.save(
                        RolesEntity.builder()
                                .name(RoleType.ROLE_USER.name())
                                .build()
                ));

        User user = User.builder()
                .name(request.name())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .roles(Set.of(role))
                .build();

        userRepository.save(user);
    }

    public TokenResponseDto login(LoginRequestDto request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                ));

        String token = tokenProvider.generateToken(authentication);

        return new TokenResponseDto(token, expiration);
    }
}