package ch.vinos3.backend.security;

import ch.vinos3.backend.user.Role;
import ch.vinos3.backend.user.User;
import ch.vinos3.backend.user.UserRepository;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {
    @Mock UserRepository userRepository;
    @InjectMocks JwtService service;
    User user;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "jwtSecret",
                Base64.getEncoder().encodeToString("test-only-secret-with-at-least-32-bytes".getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        ReflectionTestUtils.setField(service, "jwtExpirationTime", 15);
        user = User.builder().uuid(UUID.randomUUID()).username("max").roles(List.of(Role.CUSTOMER)).build();
    }

    @Test
    void generatedTokenContainsUserRolesAndExpiration() {
        long before = System.currentTimeMillis();
        String token = service.generateToken(user);
        assertEquals(user.getUuid(), service.extractUserUuid(token));
        assertEquals(List.of("CUSTOMER"), service.extractRoles(token));
        assertTrue(service.isTokenValid(token, user));
        assertFalse(service.isTokenExpired(token));
        Date expiration = service.extractExpiration(token);
        assertTrue(expiration.getTime() >= before + 899_000);
        assertTrue(expiration.getTime() <= System.currentTimeMillis() + 900_000);
    }

    @Test
    void tokenIsInvalidForDifferentUser() {
        User other = User.builder().uuid(UUID.randomUUID()).build();
        assertFalse(service.isTokenValid(service.generateToken(user), other));
    }

    @Test
    void extractUsernameLoadsCurrentUser() {
        when(userRepository.findById(user.getUuid())).thenReturn(Optional.of(user));
        assertEquals("max", service.extractUsername(service.generateToken(user)));
    }

    @Test
    void expiredTokenIsRejected() {
        ReflectionTestUtils.setField(service, "jwtExpirationTime", -1);
        String token = service.generateToken(user);
        assertThrows(ExpiredJwtException.class, () -> service.isTokenValid(token, user));
    }

    @Test
    void tokenSignedWithDifferentKeyIsRejected() {
        String token = service.generateToken(user);
        ReflectionTestUtils.setField(service, "jwtSecret",
                Base64.getEncoder().encodeToString("another-test-secret-at-least-32-bytes".getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        assertThrows(JwtException.class, () -> service.isTokenValid(token, user));
    }
}
