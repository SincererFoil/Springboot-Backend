package ch.vinos3.backend.cart.user.repository;

import ch.vinos3.backend.cart.user.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.User;

import java.util.Optional;
import java.util.UUID;

public interface CartRepository extends JpaRepository<Cart, UUID> {
    Optional<Cart> findById(UUID id);
    Optional<Cart> findByUserUuid(UUID userUuid);
    Optional<Cart> findByUser(User user);
}
