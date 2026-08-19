package ch.vinos3.backend.dto.cart.user;

import java.util.UUID;

public record AddProductToCartRequest(
        UUID productUuid,
        int amount
) {
}
