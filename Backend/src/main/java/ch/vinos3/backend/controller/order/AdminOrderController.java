package ch.vinos3.backend.controller.order;

import ch.vinos3.backend.dto.order.admin.OrderAdminResponse;
import ch.vinos3.backend.dto.order.admin.UpdateOrderStatusRequest;
import ch.vinos3.backend.order.Order;
import ch.vinos3.backend.order.OrderStatus;
import ch.vinos3.backend.service.MailService;
import ch.vinos3.backend.service.OrderService;
import ch.vinos3.backend.user.User;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/admin/orders")
public class AdminOrderController {

    private final OrderService orderService;
    private final MailService mailService;


    @PatchMapping("/{uuid}/cancel")
    public void cancelOrder(@PathVariable UUID uuid) {
        orderService.cancelOrder(uuid);
        User user = orderService.getOrderById(uuid).getUser();
        mailService.sendCancellationConfirmationMail(user.getEmail(), user.getFirstName(), user.getLastName());
    }

    @PatchMapping("/{uuid}/status")
    public void setOrderStatus(@PathVariable UUID uuid, @RequestBody UpdateOrderStatusRequest request) {
        orderService.updateOrderStatus(uuid, request.status());
    }

    @GetMapping("/user/{userUuid}")
    public List<OrderAdminResponse> getOrdersByUser(@PathVariable UUID userUuid) {
        return orderService.getAllOrders()
                .stream()
                .filter(order ->
                        order.getUser() != null &&
                                order.getUser().getUuid().equals(userUuid)
                )
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/status/{status}")
    public List<OrderAdminResponse> getOrderStatus(@PathVariable OrderStatus status) {
        return orderService.getAllOrders()
                .stream()
                .filter(order -> order.getStatus().equals(status))
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{uuid}")
    public OrderAdminResponse getOrder(@PathVariable UUID uuid) {
        return toResponse(orderService.getOrderById(uuid));
    }

    @GetMapping
    public List<OrderAdminResponse> getAllOrders() {
        return orderService.getAllOrders()
                .stream()
                .map(this::toResponse)
                .toList();
    }


    private OrderAdminResponse toResponse(Order order) {
        return new OrderAdminResponse(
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