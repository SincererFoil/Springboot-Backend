package ch.vexis.backend.dto.auth.register;

public record RegisterResponse(
        String accessToken,
        String refreshToken
) {
}
