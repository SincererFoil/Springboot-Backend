package ch.vinos3.backend.controller.cart.guest;

import ch.vinos3.backend.dto.cart.guest.AddGuestCartItemRequest;
import ch.vinos3.backend.dto.cart.guest.GuestCartItemResponse;
import ch.vinos3.backend.dto.cart.guest.GuestCartResponse;
import ch.vinos3.backend.dto.cart.guest.UpdateGuestCartItemRequest;
import ch.vinos3.backend.product.Product;
import ch.vinos3.backend.service.GuestCartService;
import ch.vinos3.backend.service.ProductService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/cart/guest")
public class GuestCartController {

    private final GuestCartService guestCartService;
    private final ProductService productService;

    @PostMapping
    public GuestCartResponse createCart() {
        String token = guestCartService.createCart();
        return new GuestCartResponse(
                token,
                List.of(),
                0,
                BigDecimal.ZERO
        );
    }

    @GetMapping("/{token}")
    public GuestCartResponse getCart(@PathVariable String token) {
        List<GuestCartItemResponse> items = guestCartService.getAllCartItems(token)
                .stream()
                .map(item -> {
                    Product product = productService.getProductById(item.uuid());
                    return new GuestCartItemResponse(
                            product.getUuid(),
                            product.getName(),
                            product.getSlug(),
                            product.getImageUrl(),
                            product.getPrice(),
                            item.amount(),
                            product.getFinalPrice(),
                            product.getFinalPrice().multiply(BigDecimal.valueOf(item.amount()))

                            );
                }).toList();

        return new GuestCartResponse(
                token, items,
                guestCartService.getTotalItems(token),
                guestCartService.getTotalPrice(token)
        );
    }

    @PostMapping("/{token}/items")
    public void addItemToCart(@PathVariable String token, @Valid @RequestBody AddGuestCartItemRequest request) {
        guestCartService.addProduct(token, request.productUuid(), request.amount());
    }

    @PatchMapping("/{token}/items/{productUuid}")
    public void updateItemInCart(@PathVariable String token, @PathVariable UUID productUuid, @Valid @RequestBody UpdateGuestCartItemRequest request) {
        guestCartService.updateProductAmount(token, productUuid, request.amount());
    }

    @DeleteMapping("/{token}/items/{productUuid}")
    public void deleteItemInCart(@PathVariable String token, @PathVariable UUID productUuid) {
        guestCartService.removeProduct(token, productUuid);
    }

    @DeleteMapping("/{token}/items")
    public void removeAllItemsFromCart(@PathVariable String token) {
        guestCartService.clearCart(token);
    }

    @DeleteMapping("/{token}")
    public void deleteCart(@PathVariable String token) {
        guestCartService.deleteCart(token);
    }







}
