package ch.vexis.backend.dto.order;

import ch.vexis.backend.order.OrderStatus;
import tools.jackson.databind.DatabindException;

import javax.xml.crypto.Data;
import java.math.BigDecimal;
import java.util.Date;
import java.util.UUID;

public record OrderResponse(
        
        UUID uuid,
        String email,
        String firstName,
        String lastName,
        BigDecimal totalPrice,
        OrderStatus status,
        Date createdAt

) {
}
