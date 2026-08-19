package ch.vexis.backend.dto.order.admin;

import ch.vexis.backend.order.OrderStatus;

public record UpdateOrderStatusRequest(OrderStatus status) {
}
