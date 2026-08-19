package ch.vexis.backend.security;

import ch.vexis.backend.user.User;
import ch.vexis.backend.user.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class JwtService {

    @Value("${JWT_SECRET}")
    private String jwtSecret;

    @Value("${JWT_EXPIRATION}")
    private int jwtExpirationTime;

    private final UserRepository userRepository;

    public boolean isTokenValid(String token, User user) {
        Claims claims = extractAllClaims(token);

        boolean isNotExpired = claims.getExpiration().after(new Date());
        boolean uuidMatches = claims.getSubject().equals(user.getUuid().toString());

        return isNotExpired && uuidMatches;
    }

    public Date extractExpiration(String token) {
        return extractAllClaims(token).getExpiration();
    }

    public String extractUsername(String token) {
        String uuid = extractAllClaims(token).getSubject();

        return userRepository.findById(UUID.fromString(uuid))
                .orElseThrow(() -> new IllegalArgumentException("UUID does not exist in the database"))
                .getUsername();
    }

    public UUID extractUserUuid(String token) {
        return UUID.fromString(extractAllClaims(token).getSubject());
    }

    public List<String> extractRoles(String token) {
        return extractAllClaims(token).get("roles", List.class);
    }

    public boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public String generateToken(User user) {
        return Jwts.builder()
                .subject(user.getUuid().toString())
                .claim(
                        "roles",
                        user.getRoles()
                                .stream()
                                .map(Enum::name)
                                .toList()
                )
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + ((long) jwtExpirationTime * 1000 * 60)))
                .signWith(getSigningKey(jwtSecret))
                .compact();
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey(jwtSecret))
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey getSigningKey(String secret) {
        byte[] keyBytes = Base64.getDecoder().decode(secret);

        return Keys.hmacShaKeyFor(keyBytes);
    }
}