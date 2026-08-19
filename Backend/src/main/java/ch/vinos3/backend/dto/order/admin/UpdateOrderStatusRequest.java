package ch.vinos3.backend.dto.order.admin;

import ch.vinos3.backend.order.OrderStatus;

public record UpdateOrderStatusRequest(OrderStatus status) {
}
