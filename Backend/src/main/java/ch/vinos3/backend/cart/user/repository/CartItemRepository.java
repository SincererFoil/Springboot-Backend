package ch.vinos3.backend.cart.user.repository;

import ch.vinos3.backend.cart.user.Cart;
import ch.vinos3.backend.cart.user.CartItem;
import ch.vinos3.backend.product.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CartItemRepository extends JpaRepository<CartItem, UUID> {
    Optional<CartItem> findByCartAndProduct(Cart cart, Product product);
}

