package ch.vinos3.backend.dto.auth.login;

public record LoginResponse(
        String accessToken,
        String refreshToken
) {
}
