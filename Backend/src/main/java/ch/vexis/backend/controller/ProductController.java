package ch.vexis.backend.controller;

import ch.vexis.backend.category.Category;
import ch.vexis.backend.dto.product.ProductResponse;
import ch.vexis.backend.product.Product;
import ch.vexis.backend.service.ProductService;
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
        return productService.getAllProducts().stream().map(this::toResponse).toList();
    }

    @GetMapping("/{uuid}")
    public ProductResponse productById(@PathVariable UUID uuid) {
        return toResponse(productService.getProductById(uuid));
    }

    @GetMapping("/slug/{slug}")
    public ProductResponse productBySlug(@PathVariable String slug) {
        return toResponse(productService.getProductBySlug(slug));
    }

    @GetMapping("/active")
    public List<ProductResponse> activeProducts() {
        return productService.getAllActiveProducts().stream().map(this::toResponse).toList();
    }

    @GetMapping("/search")
    public List<ProductResponse> searchProducts(@RequestParam String query) {
        return productService.searchProducts(query).stream().map(this::toResponse).toList();
    }

    @GetMapping("/country/{country}")
    public List<ProductResponse> productsByCountry(@PathVariable String country) {
        return productService.getProductsByCountry(country).stream().map(this::toResponse).toList();
    }

    @GetMapping("/producer/{producer}")
    public List<ProductResponse> getProductsByProducer(@PathVariable String producer) {
        return productService.getProductsByProducer(producer).stream().map(this::toResponse).toList();
    }

    @GetMapping("/category/{category}")
    public List<ProductResponse> getProductsByCategory(@PathVariable UUID category) {
        return productService.getProductsByCategory(category).stream().map(this::toResponse).toList();
    }

    @GetMapping("/wine-type/{wineTypeUuid}")
    public List<ProductResponse> getProductsByWineType(@PathVariable UUID wineTypeUuid) {
        return productService.getProductsByWineType(wineTypeUuid).stream().map(this::toResponse).toList();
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
