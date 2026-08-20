package ch.vinos3.backend.dto.auth.twofa;

public record TwoFactorEnableConfirmRequest(
        String challengeId,
        String code
) {
}
