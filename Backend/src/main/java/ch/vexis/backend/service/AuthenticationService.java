package ch.vexis.backend.service;

import ch.vexis.backend.dto.auth.login.LoginResponse;
import ch.vexis.backend.dto.auth.register.RegisterRequest;
import ch.vexis.backend.dto.auth.register.RegisterResponse;
import ch.vexis.backend.security.JwtService;
import ch.vexis.backend.security.RefreshToken;
import ch.vexis.backend.security.RefreshTokenService;
import ch.vexis.backend.user.Role;
import ch.vexis.backend.user.User;
import ch.vexis.backend.user.UserRepository;
import jakarta.validation.constraints.NotBlank;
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

    public LoginResponse login(String username, String password) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));

        User user = userRepository.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("User does not exist!"));
        String refreshToken = refreshTokenService.createRefreshToken(user);

        return  new LoginResponse(jwtService.generateToken(user), refreshToken);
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
            throw new IllegalArgumentException("Email already exists!");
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

        return new RegisterResponse(jwtService.generateToken(user), refreshTokenService.createRefreshToken(user));
    }

}
