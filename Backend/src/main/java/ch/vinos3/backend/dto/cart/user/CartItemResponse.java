package ch.vinos3.backend.dto.cart.user;

import java.math.BigDecimal;
import java.util.UUID;

public record CartItemResponse(

        UUID productUuid,
        String name,
        String slug,
        String imageUrl,
        BigDecimal price,
        BigDecimal finalPrice,
        int amount,
        BigDecimal totalPrice

) {
}
