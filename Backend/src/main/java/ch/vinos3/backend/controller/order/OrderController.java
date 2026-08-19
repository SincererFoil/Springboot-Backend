package ch.vinos3.backend.controller.order;

import ch.vinos3.backend.dto.order.ConfirmOrderCancellationRequest;
import ch.vinos3.backend.dto.order.CreateOrderRequest;
import ch.vinos3.backend.dto.order.OrderResponse;
import ch.vinos3.backend.order.Order;
import ch.vinos3.backend.service.OrderService;
import ch.vinos3.backend.user.User;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/{uuid}/cancel/request")
    public void requestCancel(
            @AuthenticationPrincipal User user,
            @PathVariable UUID uuid
    ) {
        orderService.requestCancellation(user.getUuid(), uuid);
    }

    @PostMapping("/{uuid}/cancel/confirm")
    public void confirmCancel(
            @AuthenticationPrincipal User user,
            @PathVariable UUID uuid,
            @Valid @RequestBody ConfirmOrderCancellationRequest request
    ) {
       orderService.confirmCancellation(user, uuid, request.code());
    }


    @PostMapping
    public void createOrder(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CreateOrderRequest request
    ) {

        if (user == null) {

            if (request.cartToken() == null || request.cartToken().isEmpty()) {
                throw new IllegalArgumentException("Invalid cartToken");
            }

            orderService.createGuestOrder(
                    request.cartToken(),
                    request.email(),
                    request.firstName(),
                    request.lastName(),
                    request.address().street(),
                    request.address().houseNumber(),
                    request.address().postalCode(),
                    request.address().city(),
                    request.address().country()
            );

            return;
        }

        orderService.createUserOrder(
                user,
                request.email(),
                request.firstName(),
                request.lastName(),
                request.address().street(),
                request.address().houseNumber(),
                request.address().postalCode(),
                request.address().city(),
                request.address().country()
        );
    }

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
