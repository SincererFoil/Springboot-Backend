package ch.vinos3.backend.dto.cart.user;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CartResponse(

        UUID cartUuid,
        List<CartItemResponse> items,
        int totalItems,
        BigDecimal totalPrice

) {
}
