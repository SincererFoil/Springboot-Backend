package ch.vexis.backend.controller.cart.user;

import ch.vexis.backend.cart.user.Cart;
import ch.vexis.backend.cart.user.CartItem;
import ch.vexis.backend.dto.cart.user.AddProductToCartRequest;
import ch.vexis.backend.dto.cart.user.CartItemResponse;
import ch.vexis.backend.dto.cart.user.CartResponse;
import ch.vexis.backend.dto.cart.user.UpdateProductAmountInCartRequest;
import ch.vexis.backend.product.Product;
import ch.vexis.backend.service.CartService;
import ch.vexis.backend.user.User;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/cart/user")
public class CartController {

    private final CartService cartService;

    @DeleteMapping
    public void deleteCart(@AuthenticationPrincipal User user) {
        cartService.deleteCart(user);
    }

    @DeleteMapping("/items")
    public void clearCart(@AuthenticationPrincipal User user) {
        cartService.clearCart(user);
    }

    @DeleteMapping("/items/{productUuid}")
    public void removeProduct(@AuthenticationPrincipal User user, @PathVariable UUID productUuid) {
        cartService.removeProduct(user, productUuid);
    }

    @PatchMapping("/items/{productUuid}")
    public void updateProductAmount(
            @AuthenticationPrincipal User user,
            @PathVariable UUID productUuid,
            @Valid @RequestBody UpdateProductAmountInCartRequest request
    ) {
        cartService.updateProductAmount(
                user,
                productUuid,
                request.amount()
        );
    }

    @PostMapping("/items")
    public CartResponse addProduct(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody AddProductToCartRequest request
    ) {

        cartService.addProduct(
                user,
                request.productUuid(),
                request.amount()
        );

        Cart cart = cartService.getCart(user);

        return new CartResponse(
                cart.getUuid(),
                cart.getItems()
                        .stream()
                        .map(this::toItemResponse)
                        .toList(),
                cartService.getTotalItems(user),
                cartService.getTotalPrice(user)
        );
    }

    @PostMapping
    public CartResponse createCart(@AuthenticationPrincipal User user) {

        Cart cart = cartService.createCart(user);

        return new CartResponse(
                cart.getUuid(),
                cart.getItems()
                        .stream()
                        .map(this::toItemResponse)
                        .toList(),
                cartService.getTotalItems(user),
                cartService.getTotalPrice(user)
        );
    }

    @GetMapping
    public CartResponse getCart(@AuthenticationPrincipal User user) {

        Cart cart = cartService.getCart(user);

        return new CartResponse(
                cart.getUuid(),
                cart.getItems()
                        .stream()
                        .map(this::toItemResponse)
                        .toList(),
                cartService.getTotalItems(user),
                cartService.getTotalPrice(user)
        );
    }

    private CartItemResponse toItemResponse(CartItem item) {

        Product product = item.getProduct();

        return new CartItemResponse(
                product.getUuid(),
                product.getName(),
                product.getSlug(),
                product.getImageUrl(),
                product.getPrice(),
                product.getFinalPrice(),
                item.getAmount(),
                product.getFinalPrice()
                        .multiply(BigDecimal.valueOf(item.getAmount()))
        );
    }
}