package ch.vinos3.backend.service;

import ch.vinos3.backend.cart.user.Cart;
import ch.vinos3.backend.cart.user.CartItem;
import ch.vinos3.backend.order.Order;
import ch.vinos3.backend.order.OrderItem;
import ch.vinos3.backend.order.OrderStatus;
import ch.vinos3.backend.order.repository.OrderRepository;
import ch.vinos3.backend.product.Product;
import ch.vinos3.backend.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    @Mock OrderRepository orderRepository;
    @Mock CartService cartService;
    @Mock GuestCartService guestCartService;
    @Mock ProductService productService;
    @Mock MailService mailService;
    @Mock StringRedisTemplate redisTemplate;
    @InjectMocks OrderService service;
    User user;
    Product product;
    Cart cart;

    @BeforeEach
    void setUp() {
        user = User.builder().uuid(UUID.randomUUID()).build();
        product = Product.builder().uuid(UUID.randomUUID()).active(true).name("Wein")
                .price(new BigDecimal("19.95")).discountPercent(new BigDecimal("10")).build();
        cart = Cart.builder().user(user).build();
    }

    @Test
    void createUserOrderStoresDiscountedPricesAndClearsCart() {
        cart.getItems().add(CartItem.builder().product(product).amount(2).build());
        when(cartService.getCart(user)).thenReturn(cart);
        when(productService.hasEnoughStock(product.getUuid(), 2)).thenReturn(true);
        createOrder();
        ArgumentCaptor<Order> saved = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(saved.capture());
        Order order = saved.getValue();
        assertEquals(new BigDecimal("35.90"), order.getTotalPrice());
        assertEquals(new BigDecimal("17.95"), order.getItems().getFirst().getUnitPrice());
        assertSame(order, order.getItems().getFirst().getOrder());
        assertSame(user, order.getUser());
        assertEquals(OrderStatus.PENDING, order.getStatus());
        verify(productService).decreaseStock(product.getUuid(), 2);
        verify(cartService).clearCart(user);
    }

    @Test
    void createUserOrderRejectsEmptyCart() {
        when(cartService.getCart(user)).thenReturn(cart);
        assertThrows(IllegalArgumentException.class, this::createOrder);
        verify(orderRepository, never()).save(any());
        verify(cartService, never()).clearCart(any());
    }

    @Test
    void createUserOrderRejectsInsufficientStock() {
        cart.getItems().add(CartItem.builder().product(product).amount(2).build());
        when(cartService.getCart(user)).thenReturn(cart);
        assertThrows(IllegalArgumentException.class, this::createOrder);
        verify(orderRepository, never()).save(any());
        verify(productService, never()).decreaseStock(any(), anyInt());
        verify(cartService, never()).clearCart(any());
    }

    @Test
    void cancelOrderRestoresStock() {
        UUID id = UUID.randomUUID();
        Order order = Order.builder().status(OrderStatus.PENDING)
                .items(List.of(OrderItem.builder().product(product).amount(2).build())).build();
        when(orderRepository.findById(id)).thenReturn(Optional.of(order));
        service.cancelOrder(id);
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        verify(productService).increaseStock(product.getUuid(), 2);
        verify(orderRepository).save(order);
    }

    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, names = {"PROCESSING", "SHIPPED", "DELIVERED"})
    void updateOrderStatusRejectsSkippedTransitions(OrderStatus status) {
        UUID id = UUID.randomUUID();
        Order order = Order.builder().status(OrderStatus.PENDING).build();
        when(orderRepository.findById(id)).thenReturn(Optional.of(order));
        assertThrows(IllegalArgumentException.class, () -> service.updateOrderStatus(id, status));
        assertEquals(OrderStatus.PENDING, order.getStatus());
        verify(orderRepository, never()).save(any());
    }

    private void createOrder() {
        service.createUserOrder(user, "test@example.com", "Max", "Muster",
                "Teststrasse", "1", "8000", "Zürich", "CH");
    }
}
