package ch.vinos3.backend.service;

import ch.vinos3.backend.cart.guest.GuestCart;
import ch.vinos3.backend.cart.guest.GuestCartItem;
import ch.vinos3.backend.product.Product;
import lombok.AllArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@Service
public class GuestCartService {

    private final RedisTemplate<String, GuestCart> redisTemplate;
    private final ProductService productService;

    private static final Duration CART_SAVE_DURATION = Duration.ofDays(2);


    /**
     * Creates a new Guest Cart
     *
     * @return returns the Guest Cart Token
     */
    public String createCart() {

        String token = UUID.randomUUID().toString();

        GuestCart guestCart = new GuestCart(
                token,
                new ArrayList<>()
        );

        redisTemplate.opsForValue()
                .set(
                        getRedisKey(token),
                        guestCart,
                        CART_SAVE_DURATION
                );

        return token;
    }


    /**
     * Adds a Product to the Guest Cart
     *
     * @param token the Guest Cart Token
     * @param productUuid the Product UUID
     * @param amount the amount
     */
    public void addProduct(String token, UUID productUuid, int amount) {

        // Loads the Guest Cart
        GuestCart guestCart = getCart(token);

        // Checks if the Amount is valid
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero!");
        }

        // Loads the Product
        Product product = productService.getProductById(productUuid);

        // Checks if the Product is active
        if (!product.isActive()) {
            throw new IllegalArgumentException("Product does not exist or is not available!");
        }

        // Checks if the Product already exists in the Cart
        GuestCartItem existingItem = guestCart.getItems()
                .stream()
                .filter(item -> item.uuid().equals(productUuid))
                .findFirst()
                .orElse(null);

        if (existingItem != null) {

            int newAmount = existingItem.amount() + amount;

            // Checks if the Product has enough Stock
            if (!productService.hasEnoughStock(productUuid, newAmount)) {
                throw new IllegalArgumentException("Product does not have enough stock!");
            }

            // Removes the old Cart Item
            guestCart.getItems().remove(existingItem);

            // Adds the updated Cart Item
            guestCart.getItems().add(
                    new GuestCartItem(
                            productUuid,
                            newAmount
                    )
            );

        } else {

            // Checks if the Product has enough Stock
            if (!productService.hasEnoughStock(productUuid, amount)) {
                throw new IllegalArgumentException("Product does not have enough stock!");
            }

            // Adds the Product to the Cart
            guestCart.getItems().add(
                    new GuestCartItem(
                            productUuid,
                            amount
                    )
            );
        }

        // Saves the Guest Cart
        saveCart(guestCart);
    }


    /**
     * Updates the amount of a Product in the Guest Cart
     *
     * @param token the Guest Cart Token
     * @param productUuid the Product UUID
     * @param amount the new Amount
     */
    public void updateProductAmount(String token, UUID productUuid, int amount) {

        // Loads the Guest Cart
        GuestCart guestCart = getCart(token);

        // Checks if the Amount is valid
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero!");
        }

        // Loads the Product
        Product product = productService.getProductById(productUuid);

        // Checks if the Product is active
        if (!product.isActive()) {
            throw new IllegalArgumentException("Product does not exist or is not active!");
        }

        // Checks if the Product has enough Stock
        if (!productService.hasEnoughStock(productUuid, amount)) {
            throw new IllegalArgumentException("Product does not have enough stock!");
        }

        // Loads the Cart Item
        GuestCartItem existingItem = guestCart.getItems()
                .stream()
                .filter(item -> item.uuid().equals(productUuid))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Product is not in the Cart!"));

        // Removes the old Cart Item
        guestCart.getItems().remove(existingItem);

        // Adds the Cart Item with the new Amount
        guestCart.getItems().add(
                new GuestCartItem(
                        productUuid,
                        amount
                )
        );

        // Saves the Guest Cart
        saveCart(guestCart);
    }


    /**
     * Removes a Product from the Guest Cart
     *
     * @param token the Guest Cart Token
     * @param productUuid the Product UUID
     */
    public void removeProduct(String token, UUID productUuid) {

        // Loads the Guest Cart
        GuestCart guestCart = getCart(token);

        // Loads the Cart Item
        GuestCartItem item = guestCart.getItems()
                .stream()
                .filter(guestCartItem -> guestCartItem.uuid().equals(productUuid))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Product is not in the Cart!"));

        // Removes the Product from the Cart
        guestCart.getItems().remove(item);

        // Saves the Guest Cart
        saveCart(guestCart);
    }


    /**
     * Clears the Guest Cart
     *
     * @param token the Guest Cart Token
     */
    public void clearCart(String token) {

        // Loads the Guest Cart
        GuestCart guestCart = getCart(token);

        // Clears all Items from the Cart
        guestCart.setItems(new ArrayList<>());

        // Saves the Guest Cart
        saveCart(guestCart);
    }


    /**
     * Deletes the entire Guest Cart
     *
     * @param token the Guest Cart Token
     */
    public void deleteCart(String token) {

        // Checks if the Cart exists
        if (!Boolean.TRUE.equals(redisTemplate.hasKey(getRedisKey(token)))) {
            throw new IllegalArgumentException("Cart does not exist!");
        }

        // Deletes the Cart
        redisTemplate.delete(getRedisKey(token));
    }


    /**
     * Calculates the total Price of the Guest Cart
     *
     * @param token the Guest Cart Token
     * @return returns the total Price
     */
    public BigDecimal getTotalPrice(String token) {

        // Loads the Guest Cart
        GuestCart guestCart = getCart(token);

        // Calculates the total Price
        return guestCart.getItems()
                .stream()
                .map(item -> {

                    Product product = productService.getProductById(item.uuid());

                    return product.getFinalPrice()
                            .multiply(BigDecimal.valueOf(item.amount()));

                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Returns all the Items in the Guest Cart
     *
     * @param token the Guest Cart Token
     * @return returns the items
     */
    public List<GuestCartItem> getAllCartItems(String token) {

        GuestCart guestCart = getCart(token);

        // Returns the list with all the items
        return guestCart.getItems();
    }


    /**
     * Calculates the total amount of Items in the Guest Cart
     *
     * @param token the Guest Cart Token
     * @return returns the total Item amount
     */
    public int getTotalItems(String token) {

        // Loads the Guest Cart
        GuestCart guestCart = getCart(token);

        // Calculates the total Items
        return guestCart.getItems()
                .stream()
                .map(GuestCartItem::amount)
                .reduce(0, Integer::sum);
    }


    /**
     * Loads a Guest Cart
     *
     * @param token the Guest Cart Token
     * @return returns the Guest Cart
     */
    private GuestCart getCart(String token) {

        // Loads the Cart from Redis
        GuestCart guestCart = redisTemplate.opsForValue()
                .get(getRedisKey(token));

        // Checks if the Cart exists
        if (guestCart == null) {
            throw new IllegalArgumentException("Cart does not exist!");
        }

        return guestCart;
    }


    /**
     * Saves a Guest Cart and resets the expiration Time
     *
     * @param cart the Guest Cart
     */
    private void saveCart(GuestCart cart) {

        redisTemplate.opsForValue()
                .set(
                        getRedisKey(cart.getToken()),
                        cart,
                        CART_SAVE_DURATION
                );
    }


    /**
     * Generates the Redis Key
     *
     * @param token the Guest Cart Token
     * @return returns the Redis Key
     */
    private String getRedisKey(String token) {
        return "cart:guest:" + token;
    }
}