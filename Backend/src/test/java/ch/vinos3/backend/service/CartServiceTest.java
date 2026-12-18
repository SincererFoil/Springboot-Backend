package ch.vinos3.backend.service;

import ch.vinos3.backend.cart.user.Cart;
import ch.vinos3.backend.cart.user.CartItem;
import ch.vinos3.backend.cart.user.repository.CartRepository;
import ch.vinos3.backend.product.Product;
import ch.vinos3.backend.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {
    @Mock CartRepository cartRepository;
    @Mock ProductService productService;
    @InjectMocks CartService service;
    User user;
    Cart cart;
    Product product;

    @BeforeEach
    void setUp() {
        user = User.builder().uuid(UUID.randomUUID()).build();
        cart = Cart.builder().user(user).build();
        product = Product.builder().uuid(UUID.randomUUID()).active(true).stock(5).price(new BigDecimal("19.95")).discountPercent(new BigDecimal("10")).build();
        when(cartRepository.findByUserUuid(user.getUuid())).thenReturn(Optional.of(cart));
    }

    @Test
    void addProductCreatesCartItem() {
        when(productService.getProductById(product.getUuid())).thenReturn(product);
        service.addProduct(user, product.getUuid(), 2);
        assertEquals(1, cart.getItems().size());
        CartItem item = cart.getItems().getFirst();
        assertSame(product, item.getProduct());
        assertSame(cart, item.getCart());
        assertEquals(2, item.getAmount());
        verify(cartRepository).save(cart);
    }

    @Test
    void addProductCombinesExistingAmount() {
        cart.getItems().add(CartItem.builder().product(product).amount(2).build());
        service.addProduct(user, product.getUuid(), 3);
        assertEquals(1, cart.getItems().size());
        assertEquals(5, cart.getItems().getFirst().getAmount());
        verify(cartRepository).save(cart);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void addProductRejectsInvalidAmount(int amount) {
        assertThrows(IllegalArgumentException.class,
                () -> service.addProduct(user, product.getUuid(), amount));
        assertTrue(cart.getItems().isEmpty());
        verify(cartRepository, never()).save(any());
    }

    @Test
    void addProductRejectsCombinedAmountAboveStock() {
        cart.getItems().add(CartItem.builder().product(product).amount(4).build());
        assertThrows(IllegalArgumentException.class, () -> service.addProduct(user, product.getUuid(), 2));
        assertEquals(4, cart.getItems().getFirst().getAmount());
        verify(cartRepository, never()).save(any());
    }

    @Test
    void addProductRejectsInactiveProduct() {
        product.setActive(false);
        when(productService.getProductById(product.getUuid())).thenReturn(product);
        assertThrows(IllegalArgumentException.class, () -> service.addProduct(user, product.getUuid(), 1));
        assertTrue(cart.getItems().isEmpty());
        verify(cartRepository, never()).save(any());
    }

    @Test
    void totalPriceIncludesDiscountAndQuantities() {
        cart.getItems().add(CartItem.builder().product(product).amount(2).build());
        Product second = Product.builder().price(new BigDecimal("5.00")).build();
        cart.getItems().add(CartItem.builder().product(second).amount(3).build());
        assertEquals(new BigDecimal("50.90"), service.getTotalPrice(user));
        assertEquals(5, service.getTotalItems(user));
    }
}
