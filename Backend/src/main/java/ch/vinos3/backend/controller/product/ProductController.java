package ch.vinos3.backend.controller.product;

import ch.vinos3.backend.category.Category;
import ch.vinos3.backend.dto.product.ProductResponse;
import ch.vinos3.backend.exception.ProductNotFoundException;
import ch.vinos3.backend.product.Product;
import ch.vinos3.backend.service.ProductService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public List<ProductResponse> products() {
        return productService.getAllActiveProducts()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{uuid}")
    public ProductResponse productById(@PathVariable UUID uuid) {

        Product product = productService.getProductById(uuid);

        if (!product.isActive()) {
            throw new ProductNotFoundException("Product does not exist!");
        }

        return toResponse(product);
    }

    @GetMapping("/slug/{slug}")
    public ProductResponse productBySlug(@PathVariable String slug) {

        Product product = productService.getProductBySlug(slug);

        if (!product.isActive()) {
            throw new ProductNotFoundException("Product does not exist!");
        }

        return toResponse(product);
    }

    @GetMapping("/search")
    public List<ProductResponse> searchProducts(@RequestParam String query) {
        return productService.searchProducts(query)
                .stream()
                .filter(Product::isActive)
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/country/{country}")
    public List<ProductResponse> productsByCountry(@PathVariable String country) {
        return productService.getProductsByCountry(country)
                .stream()
                .filter(Product::isActive)
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/producer/{producer}")
    public List<ProductResponse> getProductsByProducer(@PathVariable String producer) {
        return productService.getProductsByProducer(producer)
                .stream()
                .filter(Product::isActive)
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/category/{categoryUuid}")
    public List<ProductResponse> getProductsByCategory(@PathVariable UUID categoryUuid) {
        return productService.getProductsByCategory(categoryUuid)
                .stream()
                .filter(Product::isActive)
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/wine-type/{wineTypeUuid}")
    public List<ProductResponse> getProductsByWineType(@PathVariable UUID wineTypeUuid) {
        return productService.getProductsByWineType(wineTypeUuid)
                .stream()
                .filter(Product::isActive)
                .map(this::toResponse)
                .toList();
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getUuid(),
                product.getName(),
                product.getSlug(),
                product.getDescription(),
                product.getShortDescription(),
                product.getPrice(),
                product.getDiscountPercent(),
                product.getFinalPrice(),
                product.getStock(),
                product.isActive(),
                product.getProducer(),
                product.getCountry(),
                product.getRegion(),
                product.getWineType().getUuid(),
                product.getWineType().getName(),
                product.getImageUrl(),
                product.getCategories()
                        .stream()
                        .map(Category::getUuid)
                        .toList()
        );
    }
}