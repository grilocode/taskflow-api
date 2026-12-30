package com.grilo.taskflow.security.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class TokenProviderTest {

    private TokenProvider tokenProvider;

    private final String secretKey = "1234567890098765432112345678900987654321";

    @BeforeEach
    void setUp() {

        tokenProvider = new TokenProvider();

        ReflectionTestUtils.setField(tokenProvider, "key", secretKey);

        ReflectionTestUtils.setField(tokenProvider, "expiration", 3600000L);
    }

    private Authentication createAuthentication() {

        UserDetails user = User.withUsername("test")
                .password("password")
                .authorities("ROLE_USER")
                .build();

        return new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
    }

    @Test
    void shouldGenerateValidToken() {

        Authentication authentication = createAuthentication();

        String token = tokenProvider.generateToken(authentication);

        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    void shouldRejectExpiredToken() {

        Date now = new Date();

        SecretKey signingKey = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));

        String expiredToken = Jwts.builder()
                .subject("test")
                .issuedAt(new Date(now.getTime() - 20000))
                .expiration(new Date(now.getTime() - 20000))
                .signWith(signingKey)
                .compact();

        boolean result = tokenProvider.isTokenValid(expiredToken);

        assertFalse(result);
    }

    @Test
    void shouldRejectTokenWithInvalidSignature() {

        SecretKey anotherKey = Keys.hmacShaKeyFor("9876543210987654321098765432109876543210".getBytes());

        String token = Jwts.builder()
                .subject("test")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(anotherKey)
                .compact();

        assertFalse(tokenProvider.isTokenValid(token));
    }

    @Test
    void shouldReturnTrueWhenTokenIsValid() {

        Authentication authentication = createAuthentication();

        String token = tokenProvider.generateToken(authentication);

        boolean result = tokenProvider.isTokenValid(token);

        assertTrue(result);
    }

    @Test
    void shouldReturnFalseWhenTokenIsEmptyOrMalformed() {

        String token = "";

        boolean result = tokenProvider.isTokenValid(token);

        assertFalse(result);
    }

    @Test
    void shouldExtractUsernameFromToken() {

        Authentication authentication = createAuthentication();

        String token = tokenProvider.generateToken(authentication);

        String username = tokenProvider.getUsername(token);

        assertEquals("test", username);
    }
}