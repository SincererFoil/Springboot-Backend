package ch.vexis.backend.controller.order;

import ch.vexis.backend.dto.order.OrderResponse;
import ch.vexis.backend.order.Order;
import ch.vexis.backend.service.OrderService;
import ch.vexis.backend.user.User;
import lombok.AllArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    public List<OrderResponse> getOrders(@AuthenticationPrincipal User user) {
        return orderService.getOrdersByUser(user).stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{uuid}")
    public OrderResponse getOrder(@AuthenticationPrincipal User user, @PathVariable UUID uuid) {
        Order order = orderService.getOrderById(uuid);
        if (order.getUser().getUuid().equals(user.getUuid())) {
            throw new IllegalArgumentException("The Order is not from the current user");
        }
        return toResponse(order);
    }

    private OrderResponse toResponse(Order order) {
        return new OrderResponse(

                order.getUuid(),
                order.getEmail(),
                order.getFirstName(),
                order.getLastName(),
                order.getTotalPrice(),
                order.getStatus(),
                order.getCreatedAt()


        );

    }

}
