package ch.vinos3.backend.dto.order.admin;

import ch.vinos3.backend.order.OrderStatus;

import java.math.BigDecimal;
import java.util.Date;
import java.util.UUID;

public record OrderAdminResponse(

        UUID uuid,
        String email,
        String firstName,
        String lastName,
        BigDecimal totalPrice,
        OrderStatus status,
        Date createdAt

) {
}
