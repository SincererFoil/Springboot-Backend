package ch.vexis.backend.dto.auth.login;

public record LoginResponse(
        String accessToken,
        String refreshToken
) {
}
