package ch.vinos3.backend.service;

import ch.vinos3.backend.cart.user.Cart;
import ch.vinos3.backend.cart.user.CartItem;
import ch.vinos3.backend.cart.user.repository.CartRepository;
import ch.vinos3.backend.product.Product;
import ch.vinos3.backend.user.User;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.UUID;

@AllArgsConstructor
@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ch.vinos3.backend.service.ProductService productService;

    public boolean hasProduct(User user, UUID productUuid) {
        return getCart(user).getItems().stream()
                .anyMatch(item -> {
                    return item.getProduct().getUuid().equals(productUuid);
                });
    }

    public int getTotalItems(User user) {

        Cart cart = getCart(user);

        return cart.getItems()
                .stream()
                .map(item -> {
                    return item.getAmount();
                }).reduce(0, Integer::sum);

    }

    public BigDecimal getTotalPrice(User user) {
        Cart cart = getCart(user);

        return cart.getItems()
                .stream()
                .map(item -> {

                    return item.getProduct().getFinalPrice().multiply(BigDecimal.valueOf(item.getAmount()));

                }).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void deleteCart(User user) {
        Cart cart = getCart(user);

        cartRepository.delete(cart);
    }

    public void clearCart(User user) {
        Cart cart = getCart(user);
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    public void removeProduct(User user, UUID productUuid) {
        Cart cart = getCart(user);

        CartItem existingItem = cart.getItems()
                .stream()
                .filter(cartItem -> {
                    return cartItem.getProduct().getUuid().equals(productUuid);
                }).findFirst()
                .orElse(null);

        if (existingItem == null) {
            throw new IllegalArgumentException("Product is not in the cart");
        }

        cart.getItems().remove(existingItem);

        cartRepository.save(cart);
    }

    public void updateProductAmount(User user, UUID productUuid, int amount) {

        Cart cart = getCart(user);

        Product product = productService.getProductById(productUuid);

        if (!productService.hasEnoughStock(productUuid, amount)) {
            throw new IllegalArgumentException("Product does not have enough stock!");
        }

        if (!product.isActive()) {
            throw new IllegalArgumentException("Product is not Active");
        }

        if (amount < 0) {
            throw new IllegalArgumentException("Amount must be greater than zero!");
        }

        CartItem  existingItem = cart.getItems()
                .stream()
                .filter(cartItem -> cartItem.getProduct().getUuid().equals(productUuid))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Product is not in the Cart!"));

        existingItem.setAmount(amount);

        cartRepository.save(cart);

    }

    public void addProduct(User user, UUID productUuid, int amount) {

        Cart cart = getCart(user);

        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero!");
        }

        CartItem existingItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getUuid().equals(productUuid))
                .findFirst()
                .orElse(null);

        if (existingItem != null) {

            Product product = existingItem.getProduct();

            if (!product.isActive()) {
                throw new IllegalArgumentException("Product is not Active");
            }

            int newAmount = existingItem.getAmount() + amount;

            if (product.getStock() < newAmount) {
                throw new IllegalArgumentException("Product does not have enough Stock");
            }

            existingItem.setAmount(newAmount);

        } else {

            Product product = productService.getProductById(productUuid);

            if (!product.isActive()) {
                throw new IllegalArgumentException("Product is not Active");
            }

            if (product.getStock() < amount) {
                throw new IllegalArgumentException("Product does not have enough Stock");
            }

            CartItem cartItem = new CartItem();

            cartItem.setProduct(product);
            cartItem.setAmount(amount);
            cartItem.setCart(cart);

            cart.getItems().add(cartItem);
        }

        cartRepository.save(cart);
    }

    public Cart getCart(User user) {
        Cart cart = cartRepository.findByUserUuid(user.getUuid())
                .orElse(null);
        if (cart == null) {
            createCart(user);
        }

        return cartRepository.findByUserUuid(user.getUuid()).orElseThrow(() -> new IllegalArgumentException("Cart not found"));
    }

    public Cart createCart(User user) {

        if (cartRepository.findByUserUuid(user.getUuid()).isPresent()) {
            throw new IllegalArgumentException("User already has a Cart!");
        }

        Cart cart = Cart.builder()
                .user(user)
                .items(new ArrayList<>())
                .build();
        cartRepository.save(cart);
        return cart;
    }


}
