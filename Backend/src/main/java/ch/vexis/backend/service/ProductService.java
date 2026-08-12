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
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService {

    private  final ProductRepository productRepository;
    private final WineTypeRepository wineTypeRepository;
    private final CategoryRepository categoryRepository;

    /**
     * Generates a new product for sale.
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

    public void createProduct(String name, String slug, String description, String shortDescription, BigDecimal price, BigDecimal discountPercent, int stock, String producer, String country, String region, WineType wineType, String imageUrl, List<Category> categories) {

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

        // Checks if the Stock is greater than 0
        if (stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative!");
        }

        // Checks if the Discount is valid
        if (discountPercent != null && (discountPercent.compareTo(BigDecimal.ZERO) < 0 || discountPercent.compareTo(BigDecimal.valueOf(100)) > 0)) {
            throw new IllegalArgumentException("Discount must be between 0 and 100!");
        }

        // Checks if the wineType is null
        if (wineType == null) {
            throw new IllegalArgumentException("WineType cannot be null!");
        }

        // Checks if the wineType exists
        if (wineTypeRepository.findByName(wineType.getName()).isEmpty()) {
            throw new IllegalArgumentException("WineType does not exist!");
        }

        // Checks if the Categories exist
        if (categories != null) {
            for (Category category : categories) {
                if (category == null || category.getUuid() == null) {
                    throw new IllegalArgumentException("Invalid category!");
                }
                if (categoryRepository.findById(category.getUuid()).isEmpty()) {
                    throw new IllegalArgumentException("Category does not exist!");
                }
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
                .wineType(wineType)
                .imageUrl(imageUrl)
                .categories(categories)
                .build();

        // Saves the created Product
        productRepository.save(product);

    }


    /**
     * Filters for a product with a specific Unique id
     * @param uuid The Unique id of the Product
     * @return returns the product
     */
    public Product getProductById(UUID uuid) {
        return productRepository.findById(uuid).orElseThrow(() -> new  IllegalArgumentException("Product does not exist!"));
    }

    /**
     * Filters for a product with specific Slug
     * @param slug the Slug of the Product
     * @return returns the product
     */
    public Product getProductBySlug(String slug) {
        return productRepository.findBySlug(slug).orElseThrow(() -> new IllegalArgumentException("Product does not exist!"));
    }

    /**
     * Filters for a product with specific Name
     * @param name the name of the Product
     * @return returns the product
     */
    public Product getProductByName(String name) {
        return productRepository.findByName(name).orElseThrow(() -> new IllegalArgumentException("Product does not exist!"));
    }

    /**
     * This method returns all Products
     * @return returns a list with all products
     */
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    /**
     * This method returns all Products that are active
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
    public void updateProduct(UUID uuid, String name, String slug, String description, String shortDescription, BigDecimal price, BigDecimal discountPercent, int stock, String producer, String country, String region, WineType wineType, String imageUrl, List<Category> categories) {

        // Loads the product
        Product product = getProductById(uuid);

        // Checks if the updated name equals the old product name
        if (!product.getName().equals(name)) {
            // Checks if the new name already exists
            if (productRepository.findByName(name).isPresent()) {
                throw new IllegalArgumentException("Product name already exists!");
            }

            // Sets the product name to the new updated name
            product.setName(name);
        }

        // Checks if the updated slug equals the old product slug
        if (!product.getSlug().equals(slug)) {
            // Checks if the new slug already exist
            if (productRepository.findBySlug(slug).isPresent()) {
                throw new IllegalArgumentException("Product slug already exists!");
            }

            // Sets the product slug to the new updated slug
            product.setSlug(slug);
        }

        // Checks if the updated description equals the old product description
        if (!product.getDescription().equals(description)) {
            // Sets the product description to the new updated description
            product.setDescription(description);
        }

        // Checks if the updated short description equals the old product short description
        if (!product.getShortDescription().equals(shortDescription)) {
            // Sets the product short description to the new updated short description
            product.setShortDescription(shortDescription);
        }

        // Checks if the updated price equals the old product price
        if (!product.getPrice().equals(price)) {
            // Checks if the price is greater than zero
            if (price.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Product price must be greater then zero!");
            }

            // Sets the product price to the new updated price
            product.setPrice(price);
        }

        // Checks if the updated discount equals the old product discount
        if (!product.getDiscountPercent().equals(discountPercent)) {
            // Checks if the discount is not null and between 0 and 100%
            if (discountPercent != null && (discountPercent.compareTo(BigDecimal.ZERO) < 0 || discountPercent.compareTo(BigDecimal.valueOf(100)) > 0)) {
                throw new IllegalArgumentException("Discount must be between 0 and 100!");
            }

            // Sets the product discount to the new updated discount
            product.setDiscountPercent(discountPercent);
        }

        // Checks if the updated stock equals the old product stock
        if (!(product.getStock() == stock)) {
            // Checks if the Stock is negative
            if (stock < 0) {
                throw new IllegalArgumentException("Stock cannot be Negative!");
            }

            // Sets the product stock to the new updated stock
            product.setStock(stock);
        }

        // Checks if the updated producer equals the old product producer
        if (!product.getProducer().equals(producer)) {

            // Sets the new product producer
            product.setProducer(producer);
        }

        // Checks if the updated country equals the old product country
        if (!product.getCountry().equals(country)) {

            // Sets the product country to the new updated country
            product.setCountry(country);
        }



    }





}
