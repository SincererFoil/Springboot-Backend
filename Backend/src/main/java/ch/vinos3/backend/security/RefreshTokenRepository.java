package ch.vinos3.backend.security;

import ch.vinos3.backend.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<ch.vinos3.backend.security.RefreshToken, UUID> {

    Optional<ch.vinos3.backend.security.RefreshToken> findByTokenHash(String tokenHash);

    Optional<ch.vinos3.backend.security.RefreshToken> findByUser(User user);

    List<ch.vinos3.backend.security.RefreshToken> findAllByUser(User user);
}