package ch.vinos3.backend.dto.auth.verify;

public record TwoFactorAuthenticationVerificationRequest(
        String challengeId,
        String code
) {
}
