package ch.vinos3.backend.controller.auth;

import ch.vinos3.backend.dto.auth.login.LoginRequest;
import ch.vinos3.backend.dto.auth.login.LoginResponse;
import ch.vinos3.backend.dto.auth.refresh.RefreshTokenRequest;
import ch.vinos3.backend.dto.auth.refresh.RefreshTokenResponse;
import ch.vinos3.backend.dto.auth.register.RegisterRequest;
import ch.vinos3.backend.dto.auth.register.RegisterResponse;
import ch.vinos3.backend.dto.auth.twofa.TwoFactorEnableConfirmRequest;
import ch.vinos3.backend.dto.auth.verify.TwoFactorAuthenticationVerificationRequest;
import ch.vinos3.backend.security.RefreshTokenService;
import ch.vinos3.backend.service.AuthenticationService;
import ch.vinos3.backend.service.TwoFactorService;
import ch.vinos3.backend.user.User;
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
    private final TwoFactorService twoFactorService;


    @PostMapping("/2fa/enable/confirm")
    public void confirmEnable2fa(
            @RequestBody TwoFactorEnableConfirmRequest request
    ) {
        twoFactorService.confirmEnable(
                request.challengeId(),
                request.code()
        );
    }

    @PostMapping("/2fa/enable/request")
    public String requestEnable2fa(@AuthenticationPrincipal User user) {
        return twoFactorService.requestEnable(user);
    }

    @PostMapping("/2fa/verify")
    public LoginResponse verify2fa(@Valid @RequestBody TwoFactorAuthenticationVerificationRequest request) {
        return authenticationService.verifyTwoFactor(request.challengeId(), request.code());
    }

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