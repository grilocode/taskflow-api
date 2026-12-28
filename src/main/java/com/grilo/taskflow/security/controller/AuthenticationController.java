package com.grilo.taskflow.security.controller;

import com.grilo.taskflow.security.dtos.LoginRequestDto;
import com.grilo.taskflow.security.dtos.RegisterRequestDto;
import com.grilo.taskflow.security.dtos.TokenResponseDto;
import com.grilo.taskflow.security.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    @PostMapping("/register")
    public void register(@RequestBody @Valid RegisterRequestDto registerRequestDto){
        authenticationService.register(registerRequestDto);
    }

    @PostMapping("/login")
    public TokenResponseDto login(@RequestBody @Valid LoginRequestDto loginRequestDto){
        return authenticationService.login(loginRequestDto);
    }
}