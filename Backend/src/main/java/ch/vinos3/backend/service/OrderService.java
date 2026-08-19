package ch.vinos3.backend.service;

import ch.vinos3.backend.order.Order;
import ch.vinos3.backend.order.OrderItem;
import ch.vinos3.backend.order.OrderStatus;
import ch.vinos3.backend.order.repository.OrderRepository;
import ch.vinos3.backend.product.Product;
import ch.vinos3.backend.user.User;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ch.vinos3.backend.service.CartService cartService;
    private final ch.vinos3.backend.service.GuestCartService guestCartService;
    private final ch.vinos3.backend.service.ProductService productService;
    private final ch.vinos3.backend.service.MailService mailService;

    private final StringRedisTemplate redisTemplate;
    private final int CANCEL_REQUEST_EXPIRATION_IN_MINUTES = 5;


    public void confirmCancellation(User user, UUID orderUuid, String code) {

        String key = "order:cancel:" + orderUuid + ":" + user.getUuid();

        String savedCode = redisTemplate.opsForValue().get(key);

        if (savedCode == null) {
            throw new IllegalArgumentException("Cancellation code expired or does not exist!");
        }

        if (!savedCode.equals(code)) {
            throw new IllegalArgumentException("Invalid cancellation code!");
        }

        Order order = getOrderById(orderUuid);

        if (order.getUser() == null || !order.getUser().getUuid().equals(user.getUuid())) {
            throw new IllegalArgumentException("Order does not belong to this user!");
        }

        cancelOrder(orderUuid);

        redisTemplate.delete(key);

        mailService.sendCancellationConfirmationMail(user.getEmail(), user.getFirstName(), user.getLastName());
    }

    public void requestCancellation(UUID userUuid, UUID orderUuid) {

        Order order = getOrderById(orderUuid);

        if (order.getUser() == null || !order.getUser().getUuid().equals(userUuid)) {
            throw new IllegalArgumentException("Order does not belong to this user!");
        }

        SecureRandom random = new SecureRandom();

        int number = random.nextInt(1_000_000);

        String code = String.format("%06d", number);

        String key = "order:cancel:" + orderUuid + ":" + userUuid;

        redisTemplate.opsForValue().set(
                key,
                code,
                Duration.ofMinutes(CANCEL_REQUEST_EXPIRATION_IN_MINUTES)
        );

        mailService.sendCancellationCodeMail(
                order.getEmail(),
                order.getFirstName(),
                order.getLastName(),
                code
        );
    }

    private boolean isValidStatusTransition(OrderStatus current, OrderStatus next) {
        return switch (current) {
            case PENDING -> next == OrderStatus.CONFIRMED
                    || next == OrderStatus.CANCELLED;

            case CONFIRMED -> next == OrderStatus.PROCESSING
                    || next == OrderStatus.CANCELLED;

            case PROCESSING -> next == OrderStatus.SHIPPED
                    || next == OrderStatus.CANCELLED;

            case SHIPPED -> next == OrderStatus.DELIVERED;

            case DELIVERED, CANCELLED -> false;
        };
    }

    public void cancelOrder(UUID orderUuid) {

        Order order = getOrderById(orderUuid);

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalArgumentException("Order is already cancelled!");
        }

        order.getItems().forEach(item ->
                productService.increaseStock(
                        item.getProduct().getUuid(),
                        item.getAmount()
                )
        );

        order.setStatus(OrderStatus.CANCELLED);

        orderRepository.save(order);
    }

    public void updateOrderStatus(UUID orderUuid, OrderStatus status) {
        Order order = getOrderById(orderUuid);

        if (status == null) {
            throw new IllegalArgumentException("Order status cannot be null!");
        }

        if (!isValidStatusTransition(order.getStatus(), status)) {
            throw new IllegalArgumentException(
                    "Cannot change order status from "
                            + order.getStatus()
                            + " to "
                            + status
            );
        }

        order.setStatus(status);

        orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public List<Order> getOrdersByUser(User user) {
        return orderRepository.findByUser(user);
    }

    public Order getOrderById(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Order with id " + orderId + " not found!")
                );
    }

    @Transactional
    public void createUserOrder(
            User user,
            String email,
            String firstName,
            String lastName,
            String street,
            String houseNumber,
            String postalCode,
            String city,
            String country
    ) {

        if (user == null) {
            throw new IllegalArgumentException("User cannot be null!");
        }

        // Loads all Items from the User Cart and creates Order Items
        List<OrderItem> orderItems = cartService.getCart(user)
                .getItems()
                .stream()
                .map(item -> {

                    Product product = item.getProduct();

                    // Checks if the Product is active
                    if (!product.isActive()) {
                        throw new IllegalArgumentException(
                                "Product " + product.getName() + " is not available!"
                        );
                    }

                    // Checks if enough Stock exists
                    if (!productService.hasEnoughStock(product.getUuid(), item.getAmount())) {
                        throw new IllegalArgumentException(
                                "Product " + product.getName() + " does not have enough stock!"
                        );
                    }

                    return OrderItem.builder()
                            .product(product)
                            .amount(item.getAmount())
                            .unitPrice(product.getFinalPrice())
                            .build();

                })
                .toList();

        if (orderItems.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item!");
        }

        // Calculates the total Price
        BigDecimal totalPrice = orderItems.stream()
                .map(item -> item.getUnitPrice()
                        .multiply(BigDecimal.valueOf(item.getAmount())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Creates the Order
        Order order = Order.builder()
                .email(email)
                .user(user)
                .city(city)
                .firstName(firstName)
                .lastName(lastName)
                .postalCode(postalCode)
                .country(country)
                .street(street)
                .houseNumber(houseNumber)
                .status(OrderStatus.PENDING)
                .items(orderItems)
                .totalPrice(totalPrice)
                .build();

        // Sets the Order of every Order Item
        orderItems.forEach(item -> item.setOrder(order));

        // Decreases the Product Stock
        orderItems.forEach(item ->
                productService.decreaseStock(
                        item.getProduct().getUuid(),
                        item.getAmount()
                )
        );

        // Saves the Order
        orderRepository.save(order);

        // Clears the User Cart
        cartService.clearCart(user);
    }

    @Transactional
    public void createGuestOrder(
            String cartToken,
            String email,
            String firstName,
            String lastName,
            String street,
            String houseNumber,
            String postalCode,
            String city,
            String country
    ) {

        // Loads all Items from the Guest Cart and creates Order Items
        List<OrderItem> orderItems = guestCartService.getAllCartItems(cartToken)
                .stream()
                .map(item -> {

                    Product product = productService.getProductById(item.uuid());

                    // Checks if the Product is active
                    if (!product.isActive()) {
                        throw new IllegalArgumentException(
                                "Product " + product.getName() + " is not available!"
                        );
                    }

                    // Checks if enough Stock exists
                    if (!productService.hasEnoughStock(product.getUuid(), item.amount())) {
                        throw new IllegalArgumentException(
                                "Product " + product.getName() + " does not have enough stock!"
                        );
                    }

                    return OrderItem.builder()
                            .product(product)
                            .amount(item.amount())
                            .unitPrice(product.getFinalPrice())
                            .build();

                })
                .toList();

        if (orderItems.isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item!");
        }

        // Calculates the total Price
        BigDecimal totalPrice = orderItems.stream()
                .map(item -> item.getUnitPrice()
                        .multiply(BigDecimal.valueOf(item.getAmount())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Creates the Guest Order
        Order order = Order.builder()
                .email(email)
                .city(city)
                .firstName(firstName)
                .lastName(lastName)
                .postalCode(postalCode)
                .country(country)
                .status(OrderStatus.PENDING)
                .street(street)
                .houseNumber(houseNumber)
                .items(orderItems)
                .totalPrice(totalPrice)
                .build();

        // Sets the Order of every Order Item
        orderItems.forEach(item -> item.setOrder(order));

        // Decreases the Product Stock
        orderItems.forEach(item ->
                productService.decreaseStock(
                        item.getProduct().getUuid(),
                        item.getAmount()
                )
        );

        // Saves the Order
        orderRepository.save(order);

        // Deletes the Guest Cart
        guestCartService.deleteCart(cartToken);
    }
}