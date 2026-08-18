package ch.vexis.backend.service;

import ch.vexis.backend.order.Order;
import ch.vexis.backend.order.OrderItem;
import ch.vexis.backend.order.OrderStatus;
import ch.vexis.backend.order.repository.OrderRepository;
import ch.vexis.backend.product.Product;
import ch.vexis.backend.user.User;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final GuestCartService guestCartService;
    private final ProductService productService;

    public void cancelOrder(UUID orderUuid) {

        Order order = getOrderById(orderUuid);

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalArgumentException("Order is already cancelled!");
        }

        order.setStatus(OrderStatus.CANCELLED);

        orderRepository.save(order);
    }

    public void updateOrderStatus(UUID orderUuid, OrderStatus status) {

        Order order = getOrderById(orderUuid);

        if (status == null) {
            throw new IllegalArgumentException("Order status cannot be null!");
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