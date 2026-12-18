package ch.vinos3.backend.service;

import ch.vinos3.backend.dto.auth.login.LoginResponse;
import ch.vinos3.backend.exception.EmailAlreadyExistsException;
import ch.vinos3.backend.security.JwtService;
import ch.vinos3.backend.security.RefreshTokenService;
import ch.vinos3.backend.user.Role;
import ch.vinos3.backend.user.User;
import ch.vinos3.backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {
    @Mock AuthenticationManager authenticationManager;
    @Mock UserRepository userRepository;
    @Mock JwtService jwtService;
    @Mock PasswordEncoder passwordEncoder;
    @Mock RefreshTokenService refreshTokenService;
    @Mock TwoFactorService twoFactorService;
    @Mock MailService mailService;
    @InjectMocks AuthenticationService service;
    User user;

    @BeforeEach
    void setUp() {
        user = User.builder().username("max").build();
    }

    @Test
    void loginReturnsTokens() {
        when(userRepository.findByUsername("max")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(user)).thenReturn("access");
        when(refreshTokenService.createRefreshToken(user)).thenReturn("refresh");
        assertEquals(new LoginResponse("access", "refresh", false, null), service.login("max", "secret"));
        verify(authenticationManager).authenticate(argThat(authentication -> authentication.getName().equals("max") && authentication.getCredentials().equals("secret")));
    }

    @Test
    void loginRequiresTwoFactorBeforeIssuingTokens() {
        user.setTwoFactorEnabled(true);
        when(userRepository.findByUsername("max")).thenReturn(Optional.of(user));
        when(twoFactorService.createChallenge(user)).thenReturn("challenge");
        assertEquals(new LoginResponse(null, null, true, "challenge"), service.login("max", "secret"));
        verifyNoInteractions(jwtService, refreshTokenService);
    }

    @Test
    void loginRejectsWrongPassword() {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Invalid credentials"));
        assertThrows(BadCredentialsException.class, () -> service.login("max", "wrong"));
        verifyNoInteractions(userRepository, jwtService, refreshTokenService);
    }

    @Test
    void registerHashesPasswordAndAssignsCustomerRole() {
        when(passwordEncoder.encode("secret")).thenReturn("hash");
        when(jwtService.generateToken(any())).thenReturn("access");
        when(refreshTokenService.createRefreshToken(any())).thenReturn("refresh");
        var response = service.register("max", "Max", "Muster", "test@example.com", "secret", null);
        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(saved.capture());
        assertEquals("hash", saved.getValue().getPasswordHash());
        assertEquals(List.of(Role.CUSTOMER), saved.getValue().getRoles());
        assertTrue(saved.getValue().isEnabled());
        assertEquals("access", response.accessToken());
        assertEquals("refresh", response.refreshToken());
        verify(mailService).sendWelcomeMail("test@example.com", "Max", "Muster");
    }

    @Test
    void registerRejectsExistingEmail() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        assertThrows(EmailAlreadyExistsException.class,
                () -> service.register("max", "Max", "Muster", "test@example.com", "secret", null));
        verify(userRepository, never()).save(any());
        verifyNoInteractions(passwordEncoder, mailService, jwtService, refreshTokenService);
    }
}
