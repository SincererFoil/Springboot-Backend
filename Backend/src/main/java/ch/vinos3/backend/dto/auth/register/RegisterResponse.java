package ch.vinos3.backend.dto.auth.register;

public record RegisterResponse(
        String accessToken,
        String refreshToken
) {
}
