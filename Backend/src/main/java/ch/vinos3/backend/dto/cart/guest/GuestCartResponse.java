package ch.vinos3.backend.dto.cart.guest;

import java.math.BigDecimal;
import java.util.List;

public record GuestCartResponse(

        String token,

        List<GuestCartItemResponse> items,

        int totalItems,

        BigDecimal totalPrice

) {
}
