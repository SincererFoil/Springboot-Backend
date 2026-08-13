package ch.vexis.backend.service;

import ch.vexis.backend.category.Category;
import ch.vexis.backend.category.CategoryRepository;
import ch.vexis.backend.product.Product;
import ch.vexis.backend.product.ProductRepository;
import ch.vexis.backend.product.type.WineType;
import ch.vexis.backend.product.type.WineTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final WineTypeRepository wineTypeRepository;
    private final CategoryRepository categoryRepository;

    /**
     * Generates a new product for sale.
     *
     * @param name the display name of the product
     * @param slug the URL friendly product identifier "example-test-1"
     * @param description the full product description
     * @param shortDescription a short description of the product
     * @param price the price of the product
     * @param discountPercent the discount percentage of the product
     * @param stock the available stock of the product
     * @param producer the producer of the product
     * @param country the country where the product was produced
     * @param region the specific region where the product was produced
     * @param wineType the wine type of the product
     * @param imageUrl the URL of the product image
     * @param categories the categories assigned to the product
     */
    public void createProduct(
            String name,
            String slug,
            String description,
            String shortDescription,
            BigDecimal price,
            BigDecimal discountPercent,
            int stock,
            String producer,
            String country,
            String region,
            WineType wineType,
            String imageUrl,
            List<Category> categories
    ) {

        // Checks if the product name already exists
        if (productRepository.findByName(name).isPresent()) {
            throw new IllegalArgumentException("Product does already exist!");
        }

        // Checks if the Slug already exists
        if (productRepository.findBySlug(slug).isPresent()) {
            throw new IllegalArgumentException("Slug does already exist!");
        }

        // Checks if the Price is greater than 0
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero!");
        }

        // Checks if the Stock is negative
        if (stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative!");
        }

        // Checks if the Discount is valid
        if (discountPercent != null &&
                (discountPercent.compareTo(BigDecimal.ZERO) < 0 ||
                        discountPercent.compareTo(BigDecimal.valueOf(100)) > 0)) {
            throw new IllegalArgumentException("Discount must be between 0 and 100!");
        }

        // Checks if the wineType is valid
        if (wineType == null || wineType.getUuid() == null) {
            throw new IllegalArgumentException("WineType cannot be null!");
        }

        // Loads the WineType from the database
        WineType existingWineType = wineTypeRepository.findById(wineType.getUuid())
                .orElseThrow(() -> new IllegalArgumentException("WineType does not exist!"));

        List<Category> existingCategories = new ArrayList<>();

        // Checks if the Categories exist
        if (categories != null) {
            for (Category category : categories) {

                if (category == null || category.getUuid() == null) {
                    throw new IllegalArgumentException("Invalid category!");
                }

                Category existingCategory = categoryRepository.findById(category.getUuid())
                        .orElseThrow(() -> new IllegalArgumentException("Category does not exist!"));

                existingCategories.add(existingCategory);
            }
        }

        // Creates the new Product
        Product product = Product.builder()
                .name(name)
                .slug(slug)
                .description(description)
                .shortDescription(shortDescription)
                .price(price)
                .discountPercent(discountPercent)
                .stock(stock)
                .producer(producer)
                .country(country)
                .region(region)
                .wineType(existingWineType)
                .imageUrl(imageUrl)
                .categories(existingCategories)
                .build();

        // Saves the created Product
        productRepository.save(product);
    }

    /**
     * Filters for a product with a specific Unique id
     *
     * @param uuid The Unique id of the Product
     * @return returns the product
     */
    public Product getProductById(UUID uuid) {
        return productRepository.findById(uuid)
                .orElseThrow(() -> new IllegalArgumentException("Product does not exist!"));
    }

    /**
     * Filters for a product with specific Slug
     *
     * @param slug the Slug of the Product
     * @return returns the product
     */
    public Product getProductBySlug(String slug) {
        return productRepository.findBySlug(slug)
                .orElseThrow(() -> new IllegalArgumentException("Product does not exist!"));
    }

    /**
     * Filters for a product with specific Name
     *
     * @param name the name of the Product
     * @return returns the product
     */
    public Product getProductByName(String name) {
        return productRepository.findByName(name)
                .orElseThrow(() -> new IllegalArgumentException("Product does not exist!"));
    }

    /**
     * This method returns all Products
     *
     * @return returns a list with all products
     */
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    /**
     * This method returns all Products that are active
     *
     * @return returns Active products as a list
     */
    public List<Product> getAllActiveProducts() {
        return productRepository.findByActiveTrue();
    }

    /**
     * Updates an existing product
     *
     * @param uuid the uuid of the product
     * @param name the new name of the product
     * @param slug the new slug of the product
     * @param description the new description of the product
     * @param shortDescription the new short description of the product
     * @param price the new price of the product
     * @param discountPercent the new discount of the product
     * @param stock the new stock of the product
     * @param producer the new producer of the product
     * @param country the new country of the product
     * @param region the new region of the product
     * @param wineType the new wine-type of the product
     * @param imageUrl the new image Url of the Product
     * @param categories the new Categories of the product
     */
    public void updateProduct(
            UUID uuid,
            String name,
            String slug,
            String description,
            String shortDescription,
            BigDecimal price,
            BigDecimal discountPercent,
            int stock,
            String producer,
            String country,
            String region,
            WineType wineType,
            String imageUrl,
            List<Category> categories
    ) {

        // Loads the product
        Product product = getProductById(uuid);

        // Checks if the updated name equals the old product name
        if (!Objects.equals(product.getName(), name)) {

            // Checks if the new name already exists
            if (productRepository.findByName(name).isPresent()) {
                throw new IllegalArgumentException("Product name already exists!");
            }

            // Sets the product name to the new updated name
            product.setName(name);
        }

        // Checks if the updated slug equals the old product slug
        if (!Objects.equals(product.getSlug(), slug)) {

            // Checks if the new slug already exists
            if (productRepository.findBySlug(slug).isPresent()) {
                throw new IllegalArgumentException("Product slug already exists!");
            }

            // Sets the product slug to the new updated slug
            product.setSlug(slug);
        }

        // Checks if the updated description equals the old product description
        if (!Objects.equals(product.getDescription(), description)) {

            // Sets the product description to the new updated description
            product.setDescription(description);
        }

        // Checks if the updated short description equals the old product short description
        if (!Objects.equals(product.getShortDescription(), shortDescription)) {

            // Sets the product short description to the new updated short description
            product.setShortDescription(shortDescription);
        }

        // Checks if the updated price equals the old product price
        if (!Objects.equals(product.getPrice(), price)) {

            // Checks if the price is greater than zero
            if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Product price must be greater than zero!");
            }

            // Sets the product price to the new updated price
            product.setPrice(price);
        }

        // Checks if the updated discount equals the old product discount
        if (!Objects.equals(product.getDiscountPercent(), discountPercent)) {

            // Checks if the discount is between 0 and 100%
            if (discountPercent != null &&
                    (discountPercent.compareTo(BigDecimal.ZERO) < 0 ||
                            discountPercent.compareTo(BigDecimal.valueOf(100)) > 0)) {
                throw new IllegalArgumentException("Discount must be between 0 and 100!");
            }

            // Sets the product discount to the new updated discount
            product.setDiscountPercent(discountPercent);
        }

        // Checks if the updated stock equals the old product stock
        if (product.getStock() != stock) {

            // Checks if the Stock is negative
            if (stock < 0) {
                throw new IllegalArgumentException("Stock cannot be Negative!");
            }

            // Sets the product stock to the new updated stock
            product.setStock(stock);
        }

        // Checks if the updated producer equals the old product producer
        if (!Objects.equals(product.getProducer(), producer)) {

            // Sets the new product producer
            product.setProducer(producer);
        }

        // Checks if the updated country equals the old product country
        if (!Objects.equals(product.getCountry(), country)) {

            // Sets the product country to the new updated country
            product.setCountry(country);
        }

        // Checks if the updated region equals the old product region
        if (!Objects.equals(product.getRegion(), region)) {

            // Sets the product region to the new updated product region
            product.setRegion(region);
        }

        // Checks if the updated wine-type equals the old product wine-type
        if (!Objects.equals(product.getWineType(), wineType)) {

            // Checks if the new Wine-type is valid
            if (wineType == null || wineType.getUuid() == null) {
                throw new IllegalArgumentException("Invalid Wine Type!");
            }

            // Loads the new Wine-type from the database
            WineType existingWineType = wineTypeRepository.findById(wineType.getUuid())
                    .orElseThrow(() -> new IllegalArgumentException("The new Wine Type does not exist!"));

            // Sets the product wine-type to the new updated product wine-type
            product.setWineType(existingWineType);
        }

        // Checks if the updated ImageUrl equals the old product ImageUrl
        if (!Objects.equals(product.getImageUrl(), imageUrl)) {

            // Sets the product ImageUrl to the new updated product ImageUrl
            product.setImageUrl(imageUrl);
        }

        // Checks if the updated Categories equals the old product categories
        if (!Objects.equals(product.getCategories(), categories)) {

            // Checks if the categories are null
            if (categories == null) {
                throw new IllegalArgumentException("Categories cannot be null!");
            }

            List<Category> existingCategories = new ArrayList<>();

            // Checks if every new category exists
            for (Category category : categories) {

                if (category == null || category.getUuid() == null) {
                    throw new IllegalArgumentException("Invalid category!");
                }

                Category existingCategory = categoryRepository.findById(category.getUuid())
                        .orElseThrow(() -> new IllegalArgumentException("Category does not exist!"));

                existingCategories.add(existingCategory);
            }

            // Sets the product categories to the new updated product categories
            product.setCategories(existingCategories);
        }

        // Saves the updated Product
        productRepository.save(product);
    }

    /**
     * Deletes a Product
     *
     * @param uuid the uuid of the product
     */
    public void deleteProduct(UUID uuid) {

        // Loads the product and checks if the Product exists
        Product product = getProductById(uuid);

        // Deletes the product
        productRepository.delete(product);
    }

    /**
     * Activates a Product
     *
     * @param uuid the product unique id
     */
    public void activateProduct(UUID uuid) {

        // Loads the product and checks if the Product exists
        Product product = getProductById(uuid);

        // Checks if the Product is active
        if (product.isActive()) {
            throw new IllegalArgumentException("Product is already active!");
        }

        // Activates the Product
        product.setActive(true);

        // Saves the updated Product
        productRepository.save(product);
    }

    /**
     * Deactivates a Product
     *
     * @param uuid the product unique id
     */
    public void deactivateProduct(UUID uuid) {

        // Loads the product and checks if the Product exists
        Product product = getProductById(uuid);

        // Checks if the Product is already deactivated
        if (!product.isActive()) {
            throw new IllegalArgumentException("Product is already deactivated!");
        }

        // Deactivates the Product
        product.setActive(false);

        // Saves the updated Product
        productRepository.save(product);
    }

    /**
     * Changes the price of a specific product
     *
     * @param uuid the uuid of the product
     * @param price the new price
     */
    public void changePrice(UUID uuid, BigDecimal price) {

        // Loads the product and checks if the Product exists
        Product product = getProductById(uuid);

        // Checks if the new Price is valid
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero!");
        }

        // Checks if the Price changed
        if (!Objects.equals(product.getPrice(), price)) {

            // Sets the new Price
            product.setPrice(price);

            // Saves the updated Product
            productRepository.save(product);
        }
    }

    /**
     * Sets the Discount of a specific Product
     *
     * @param uuid the uuid of the product
     * @param discountPercent the discount in percent
     */
    public void setDiscount(UUID uuid, BigDecimal discountPercent) {

        // Loads the product and checks if the Product exists
        Product product = getProductById(uuid);

        // Checks if the Discount is valid
        if (discountPercent == null ||
                discountPercent.compareTo(BigDecimal.ZERO) < 0 ||
                discountPercent.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Discount must be between 0 and 100!");
        }

        // Sets the Discount
        product.setDiscountPercent(discountPercent);

        // Saves the updated Product
        productRepository.save(product);
    }

    /**
     * Removes the Discount of a specific Product
     *
     * @param uuid the uuid of the product
     */
    public void removeDiscount(UUID uuid) {

        // Loads the product and checks if the Product exists
        Product product = getProductById(uuid);

        // Removes the Discount
        product.setDiscountPercent(BigDecimal.ZERO);

        // Saves the updated Product
        productRepository.save(product);
    }

    /**
     * Updates the stock of a product
     *
     * @param uuid the uuid of the product
     * @param stock the new stock of the product
     */
    public void setStock(UUID uuid, int stock) {

        // Loads the product and checks if the Product exists
        Product product = getProductById(uuid);

        // Checks if the Stock is negative
        if (stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative!");
        }

        // Sets the product stock to the new stock
        product.setStock(stock);

        // Saves the updated Product
        productRepository.save(product);
    }

    /**
     * Increases the stock of a product
     *
     * @param uuid the uuid of the product
     * @param amount the amount that should be added
     */
    public void increaseStock(UUID uuid, int amount) {

        // Loads the product and checks if the Product exists
        Product product = getProductById(uuid);

        // Checks if the amount is valid
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero!");
        }

        // Increases the Stock of the product
        product.setStock(product.getStock() + amount);

        // Saves the updated Product
        productRepository.save(product);
    }

    /**
     * Decreases the stock of a product
     *
     * @param uuid the uuid of the product
     * @param amount the amount that should be removed
     */
    public void decreaseStock(UUID uuid, int amount) {

        // Loads the product and checks if the Product exists
        Product product = getProductById(uuid);

        // Checks if the amount is valid
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero!");
        }

        // Checks if enough Stock exists
        if (product.getStock() < amount) {
            throw new IllegalArgumentException("Not enough stock available!");
        }

        // Decreases the Stock of the product
        product.setStock(product.getStock() - amount);

        // Saves the updated Product
        productRepository.save(product);
    }

    /**
     * Checks if the Product is in Stock
     *
     * @param uuid the product uuid
     * @return returns true or false
     */
    public boolean isInStock(UUID uuid) {

        // Loads the product and checks if the Product exists
        Product product = getProductById(uuid);

        return product.getStock() > 0;
    }

    /**
     * Checks if the Product has a certain amount of stock
     *
     * @param uuid the uuid of the product
     * @param amount the amount
     * @return true or false
     */
    public boolean hasEnoughStock(UUID uuid, int amount) {

        // Loads the product and checks if the Product exists
        Product product = getProductById(uuid);

        // Checks if the amount is valid
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative!");
        }

        return product.getStock() >= amount;
    }

    /**
     * Changes the Wine Type of a specific Product
     *
     * @param productUuid the uuid of the product
     * @param wineTypeUuid the uuid of the new Wine Type
     */
    public void changeWineType(UUID productUuid, UUID wineTypeUuid) {

        // Loads the product and checks if the Product exists
        Product product = getProductById(productUuid);

        // Loads the Wine Type and checks if it exists
        WineType wineType = wineTypeRepository.findById(wineTypeUuid)
                .orElseThrow(() -> new IllegalArgumentException("Wine Type does not exist!"));

        // Sets the new Wine Type
        product.setWineType(wineType);

        // Saves the updated Product
        productRepository.save(product);
    }

    /**
     * Adds a Category to a specific Product
     *
     * @param productUuid the uuid of the product
     * @param categoryUuid the uuid of the category
     */
    public void addCategory(UUID productUuid, UUID categoryUuid) {

        // Loads the product and checks if the Product exists
        Product product = getProductById(productUuid);

        // Loads the Category and checks if it exists
        Category category = categoryRepository.findById(categoryUuid)
                .orElseThrow(() -> new IllegalArgumentException("Category does not exist!"));

        // Checks if the Product already has the Category
        if (product.getCategories().contains(category)) {
            throw new IllegalArgumentException("Product already has this Category!");
        }

        // Adds the Category to the Product
        product.getCategories().add(category);

        // Saves the updated Product
        productRepository.save(product);
    }

    /**
     * Removes a Category from a specific Product
     *
     * @param productUuid the uuid of the product
     * @param categoryUuid the uuid of the category
     */
    public void removeCategory(UUID productUuid, UUID categoryUuid) {

        // Loads the product and checks if the Product exists
        Product product = getProductById(productUuid);

        // Loads the Category and checks if it exists
        Category category = categoryRepository.findById(categoryUuid)
                .orElseThrow(() -> new IllegalArgumentException("Category does not exist!"));

        // Checks if the Product has the Category
        if (!product.getCategories().contains(category)) {
            throw new IllegalArgumentException("Product does not have this Category!");
        }

        // Removes the Category from the Product
        product.getCategories().remove(category);

        // Saves the updated Product
        productRepository.save(product);
    }

    /**
     * Returns all Products with a specific Wine Type
     *
     * @param wineType the Wine Type
     * @return list of Products
     */
    public List<Product> getProductsByWineType(WineType wineType) {

        // Checks if the Wine Type is valid
        if (wineType == null || wineType.getUuid() == null) {
            throw new IllegalArgumentException("Invalid Wine Type!");
        }

        // Loads the Wine Type and checks if it exists
        WineType existingWineType = wineTypeRepository.findById(wineType.getUuid())
                .orElseThrow(() -> new IllegalArgumentException("Wine Type does not exist!"));

        return productRepository.findByWineType(existingWineType);
    }

    /**
     * Returns all Products of a specific Category
     *
     * @param categoryUuid the uuid of the Category
     * @return list of Products
     */
    public List<Product> getProductsByCategory(UUID categoryUuid) {

        // Loads the Category and checks if it exists
        Category category = categoryRepository.findById(categoryUuid)
                .orElseThrow(() -> new IllegalArgumentException("Category does not exist!"));

        // Filters all Products that contain the Category
        return productRepository.findAll()
                .stream()
                .filter(product -> product.getCategories().contains(category))
                .toList();
    }

    /**
     * Returns all Products from a specific Country
     *
     * @param country the Country
     * @return list of Products
     */
    public List<Product> getProductsByCountry(String country) {

        // Filters all Products by Country
        return productRepository.findAll()
                .stream()
                .filter(product -> Objects.equals(product.getCountry(), country))
                .toList();
    }

    /**
     * Returns all Products from a specific Producer
     *
     * @param producer the Producer
     * @return list of Products
     */
    public List<Product> getProductsByProducer(String producer) {

        // Filters all Products by Producer
        return productRepository.findAll()
                .stream()
                .filter(product -> Objects.equals(product.getProducer(), producer))
                .toList();
    }

    /**
     * Searches for Products
     *
     * @param query the Search Query
     * @return list of matching Products
     */
    public List<Product> searchProducts(String query) {

        // Checks if the Search Query is valid
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Search query cannot be empty!");
        }

        String searchQuery = query.toLowerCase();

        // Searches in multiple Product fields
        return productRepository.findAll()
                .stream()
                .filter(product ->
                        containsIgnoreCase(product.getName(), searchQuery) ||
                                containsIgnoreCase(product.getSlug(), searchQuery) ||
                                containsIgnoreCase(product.getDescription(), searchQuery) ||
                                containsIgnoreCase(product.getShortDescription(), searchQuery) ||
                                containsIgnoreCase(product.getProducer(), searchQuery) ||
                                containsIgnoreCase(product.getCountry(), searchQuery) ||
                                containsIgnoreCase(product.getRegion(), searchQuery)
                )
                .toList();
    }

    /**
     * Checks if a Product with the Name already exists
     *
     * @param name the Product Name
     * @return true or false
     */
    public boolean existsByName(String name) {
        return productRepository.findByName(name).isPresent();
    }

    /**
     * Checks if a Product with the Slug already exists
     *
     * @param slug the Product Slug
     * @return true or false
     */
    public boolean existsBySlug(String slug) {
        return productRepository.findBySlug(slug).isPresent();
    }

    /**
     * Checks if a String contains another String ignoring upper and lower case
     *
     * @param value the Value
     * @param searchQuery the Search Query
     * @return true or false
     */
    private boolean containsIgnoreCase(String value, String searchQuery) {
        return value != null && value.toLowerCase().contains(searchQuery);
    }
}