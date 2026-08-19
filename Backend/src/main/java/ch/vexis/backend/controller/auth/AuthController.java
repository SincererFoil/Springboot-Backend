package ch.vexis.backend.controller.auth;

import ch.vexis.backend.dto.auth.login.LoginRequest;
import ch.vexis.backend.dto.auth.login.LoginResponse;
import ch.vexis.backend.dto.auth.refresh.RefreshTokenRequest;
import ch.vexis.backend.dto.auth.refresh.RefreshTokenResponse;
import ch.vexis.backend.dto.auth.register.RegisterRequest;
import ch.vexis.backend.dto.auth.register.RegisterResponse;
import ch.vexis.backend.security.RefreshTokenService;
import ch.vexis.backend.service.AuthenticationService;
import ch.vexis.backend.user.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthenticationService authenticationService;
    private final RefreshTokenService refreshTokenService;

    @PostMapping("/logout")
    public void logout(@Valid @RequestBody RefreshTokenRequest request) {
        refreshTokenService.revokeRefreshToken(request.refreshToken());
    }

    @PostMapping("/logout-all")
    public void logoutAll(@AuthenticationPrincipal User user) {
        refreshTokenService.revokeAllForUser(user);
    }

    @PostMapping("/refresh")
    public RefreshTokenResponse refreshToken(
            @Valid @RequestBody RefreshTokenRequest request
    ) {
        String accessToken =
                authenticationService.refreshAccessToken(
                        request.refreshToken()
                );

        return new RefreshTokenResponse(accessToken);
    }

    @PostMapping("/login")
    public LoginResponse login(
            @Valid @RequestBody LoginRequest loginRequest
    ) {
        return authenticationService.login(
                loginRequest.username(),
                loginRequest.password()
        );
    }

    @PostMapping("/register")
    public RegisterResponse register(
            @Valid @RequestBody RegisterRequest registerRequest
    ) {
        return authenticationService.register(
                registerRequest.username(),
                registerRequest.firstName(),
                registerRequest.lastName(),
                registerRequest.email(),
                registerRequest.password(),
                registerRequest.phoneNumber()
        );
    }
}