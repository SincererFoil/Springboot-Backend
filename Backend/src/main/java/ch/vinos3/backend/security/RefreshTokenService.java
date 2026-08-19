package ch.vinos3.backend.security;

import ch.vinos3.backend.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final SecureRandom secureRandom = new SecureRandom();
    private final ch.vinos3.backend.security.RefreshTokenRepository refreshTokenRepository;

    public void revokeAllForUser(User user) {
        List<ch.vinos3.backend.security.RefreshToken> tokens = refreshTokenRepository.findAllByUser(user);

        for (ch.vinos3.backend.security.RefreshToken token : tokens) {
            token.setRevoked(true);
        }

        refreshTokenRepository.saveAll(tokens);
    }

    public void revokeRefreshToken(String token) {
        ch.vinos3.backend.security.RefreshToken refreshToken = getRefreshToken(token);

        refreshToken.setRevoked(true);

        refreshTokenRepository.save(refreshToken);
    }

    public ch.vinos3.backend.security.RefreshToken getRefreshToken(String token) {
        String tokenHash = hashToken(token);

        return refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() ->
                        new IllegalArgumentException("Refresh token not found")
                );
    }

    public boolean validateRefreshToken(String token) {
        ch.vinos3.backend.security.RefreshToken refreshToken = getRefreshToken(token);

        if (refreshToken.isRevoked()) {
            throw new IllegalArgumentException("Refresh token is revoked");
        }

        if (refreshToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Refresh token expired");
        }

        return true;
    }

    public String createRefreshToken(User user) {
        String token = generateRefreshToken();
        String tokenHash = hashToken(token);

        ch.vinos3.backend.security.RefreshToken refreshToken = new ch.vinos3.backend.security.RefreshToken();

        refreshToken.setUser(user);
        refreshToken.setTokenHash(tokenHash);
        refreshToken.setExpiresAt(LocalDateTime.now().plusDays(30));
        refreshToken.setRevoked(false);
        refreshToken.setCreatedAt(LocalDateTime.now());

        refreshTokenRepository.save(refreshToken);

        return token;
    }

    private String hashToken(String token) {
        try {
            MessageDigest messageDigest =
                    MessageDigest.getInstance("SHA-256");

            byte[] digest = messageDigest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return Base64.getEncoder()
                    .encodeToString(digest);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 is not available",
                    exception
            );
        }
    }

    private String generateRefreshToken() {
        byte[] bytes = new byte[64];

        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }
}