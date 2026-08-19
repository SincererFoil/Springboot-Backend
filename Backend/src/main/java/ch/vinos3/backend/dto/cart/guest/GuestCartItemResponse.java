package ch.vinos3.backend.dto.cart.guest;

import java.math.BigDecimal;
import java.util.UUID;

public record GuestCartItemResponse(

        UUID productUuid,

        String name,

        String slug,

        String imageUrl,

        BigDecimal price,

        int amount,

        BigDecimal totalPrice,

        BigDecimal finalPrice
) {
}
