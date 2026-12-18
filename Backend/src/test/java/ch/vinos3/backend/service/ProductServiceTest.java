package ch.vinos3.backend.service;

import ch.vinos3.backend.category.CategoryRepository;
import ch.vinos3.backend.product.Product;
import ch.vinos3.backend.product.ProductRepository;
import ch.vinos3.backend.product.type.WineTypeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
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
class ProductServiceTest {
    @Mock ProductRepository productRepository;
    @Mock WineTypeRepository wineTypeRepository;
    @Mock CategoryRepository categoryRepository;
    @InjectMocks ProductService service;
    Product product;
    UUID id;

    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
        product = Product.builder().uuid(id).price(new BigDecimal("19.95")).stock(5).build();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"0", "-1"})
    void changePriceRejectsInvalidPrice(String price) {
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        assertThrows(IllegalArgumentException.class, () -> service.changePrice(id, price == null ? null : new BigDecimal(price)));
        assertEquals(new BigDecimal("19.95"), product.getPrice());
        verify(productRepository, never()).save(any());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"-1", "100.01"})
    void setDiscountRejectsInvalidDiscount(String discount) {
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        assertThrows(IllegalArgumentException.class,
                () -> service.setDiscount(id, discount == null ? null : new BigDecimal(discount)));
        verify(productRepository, never()).save(any());
    }

    @ParameterizedTest
    @CsvSource({"0,19.95", "10,17.95", "100,0.00"})
    void setDiscountCalculatesFinalPrice(String discount, String expected) {
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        service.setDiscount(id, new BigDecimal(discount));
        assertEquals(new BigDecimal(expected), product.getFinalPrice());
        verify(productRepository).save(product);
    }

    @Test
    void decreaseStockAllowsExactRemainingAmount() {
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        service.decreaseStock(id, 5);
        assertEquals(0, product.getStock());
        verify(productRepository).save(product);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 6})
    void decreaseStockRejectsInvalidOrUnavailableAmount(int amount) {
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        assertThrows(IllegalArgumentException.class, () -> service.decreaseStock(id, amount));
        assertEquals(5, product.getStock());
        verify(productRepository, never()).save(any());
    }

    @Test
    void getProductRejectsMissingProduct() {
        assertThrows(IllegalArgumentException.class, () -> service.getProductById(id));
    }
}
