package ch.vinos3.backend.service;

import ch.vinos3.backend.dto.auth.login.LoginResponse;
import ch.vinos3.backend.dto.auth.register.RegisterResponse;
import ch.vinos3.backend.exception.AccountLockedException;
import ch.vinos3.backend.exception.EmailAlreadyExistsException;
import ch.vinos3.backend.exception.UserNotFoundException;
import ch.vinos3.backend.security.JwtService;
import ch.vinos3.backend.security.RefreshToken;
import ch.vinos3.backend.security.RefreshTokenService;
import ch.vinos3.backend.user.Role;
import ch.vinos3.backend.user.User;
import ch.vinos3.backend.user.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;
    private final TwoFactorService twoFactorService;
    private final MailService mailService;

    public LoginResponse verifyTwoFactor(String challengeId, String code) {

        User user = twoFactorService.verifyChallenge(challengeId, code);

        String refreshToken = refreshTokenService.createRefreshToken(user);
        String accessToken = jwtService.generateToken(user);

        return new LoginResponse(
                accessToken,
                refreshToken,
                false,
                null
        );
    }

    public LoginResponse login(String username, String password) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));

        User user = userRepository.findByUsername(username).orElseThrow(() -> new UserNotFoundException("User does not exist!"));

        if (user.isTwoFactorEnabled()) {
            return new LoginResponse(null, null, true, twoFactorService.createChallenge(user));
        }

        if (user.getLockedUntil() != null) {
            throw new  AccountLockedException(user.getLockedUntil());
        }

        String refreshToken = refreshTokenService.createRefreshToken(user);

        return  new LoginResponse(jwtService.generateToken(user), refreshToken, false, null);
    }

    public String refreshAccessToken(String refreshToken) {

        refreshTokenService.validateRefreshToken(refreshToken);

        RefreshToken storedRefreshToken =
                refreshTokenService.getRefreshToken(refreshToken);

        User user = storedRefreshToken.getUser();

        return jwtService.generateToken(user);
    }

    public RegisterResponse register(
            String username,
            String firstName,
            String lastName,
            String email,
            String password,
            String phoneNumber
    ) {

        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username already exists!");
        }

        if (userRepository.findByEmail(email).isPresent()) {
            throw new EmailAlreadyExistsException("Email already exists!");
        }

        if (phoneNumber != null && !phoneNumber.isBlank()) {
            if (userRepository.findByPhoneNumber(phoneNumber).isPresent()) {
                throw new IllegalArgumentException("Phone Number already exists!");
            }
        }

        String passwordHash = passwordEncoder.encode(password);

        User user = User.builder()
                .username(username)
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .phoneNumber(phoneNumber)
                .passwordHash(passwordHash)
                .roles(List.of(Role.CUSTOMER))
                .enabled(true)
                .build();

        userRepository.save(user);
        mailService.sendWelcomeMail(email, firstName, lastName);
        return new RegisterResponse(jwtService.generateToken(user), refreshTokenService.createRefreshToken(user));
    }

}
