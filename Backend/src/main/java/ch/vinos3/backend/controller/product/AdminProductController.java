package ch.vinos3.backend.controller.product;

import ch.vinos3.backend.category.Category;
import ch.vinos3.backend.dto.product.admin.*;
import ch.vinos3.backend.product.Product;
import ch.vinos3.backend.product.type.WineType;
import ch.vinos3.backend.service.CategoryService;
import ch.vinos3.backend.service.ProductService;
import ch.vinos3.backend.service.WineTypeService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/admin/products")
public class AdminProductController {

    private final ProductService productService;
    private final WineTypeService wineTypeService;
    private final CategoryService categoryService;

    @PostMapping
    public void createProduct(@Valid @RequestBody CreateProductRequest request) {

        WineType wineType = wineTypeService.getWineTypeById(request.wineTypeUuid());

        List<Category> categories = request.categoryUuids() == null
                ? List.of()
                : request.categoryUuids()
                  .stream()
                  .map(categoryService::getCategoryById)
                  .toList();

        productService.createProduct(
                request.name(),
                request.slug(),
                request.description(),
                request.shortDescription(),
                request.price(),
                request.discountPercent(),
                request.stock(),
                request.producer(),
                request.country(),
                request.region(),
                wineType,
                request.imageUrl(),
                categories

        );

    }

    @DeleteMapping("/{uuid}")
    public void deleteProduct(@PathVariable UUID uuid) {
        productService.deleteProduct(uuid);
    }

    @PutMapping("/{uuid}")
    public void updateProduct(@PathVariable UUID uuid, @Valid @RequestBody UpdateProductRequest request) {

        WineType wineType = wineTypeService.getWineTypeById(request.wineTypeUuid());

        List<Category> categories = request.categoryUuids() == null
                ? List.of()
                : request.categoryUuids()
                  .stream()
                  .map(categoryService::getCategoryById)
                  .toList();
        productService.updateProduct(
                uuid,
                request.name(),
                request.slug(),
                request.description(),
                request.shortDescription(),
                request.price(),
                request.discountPercent(),
                request.stock(),
                request.producer(),
                request.country(),
                request.region(),
                wineType,
                request.imageUrl(),
                categories

        );
    }

    @PatchMapping("/{uuid}/activate")
    public void activateProduct(@PathVariable UUID uuid) {
        productService.activateProduct(uuid);
    }

    @PatchMapping("/{uuid}/deactivate")
    public void deactivateProduct(@PathVariable UUID uuid) {
        productService.deactivateProduct(uuid);
    }

    @PatchMapping("/{uuid}/stock/increase")
    public void increaseStock(@PathVariable UUID uuid, @Valid @RequestBody StockRequest request) {
        productService.increaseStock(uuid, request.amount());
    }

    @PatchMapping("/{uuid}/stock/decrease")
    public void decreaseStock(@PathVariable UUID uuid, @Valid @RequestBody StockRequest request) {
        productService.decreaseStock(uuid, request.amount());
    }

    @PatchMapping("/{uuid}/discount")
    public void setDiscount(@PathVariable UUID uuid, @Valid @RequestBody DiscountRequest request) {
        productService.setDiscount(uuid, request.discount());
    }

    @PatchMapping("/{uuid}/discount/remove")
    public void removeDiscount(@PathVariable UUID uuid) {
        productService.removeDiscount(uuid);
    }

     @PatchMapping("/{uuid}/stock")
     public void setStock(@PathVariable UUID uuid, @Valid @RequestBody StockRequest request) {
        productService.setStock(uuid, request.amount());
     }

    @PatchMapping("/{uuid}/price")
    public void changePrice(@PathVariable UUID uuid, @Valid @RequestBody PriceRequest request) {
        productService.changePrice(uuid, request.price());
    }

    @GetMapping("/{uuid}")
    public ProductAdminResponse getProduct(@PathVariable UUID uuid) {
        return toAdminResponse(productService.getProductById(uuid));
    }

    @GetMapping()
    public List<ProductAdminResponse> getAllProducts() {
        return productService.getAllProducts().stream().map(this::toAdminResponse).toList();
    }



    private ProductAdminResponse toAdminResponse(Product product) {
        return new ProductAdminResponse(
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
                product.getCategories().stream().map(Category::getUuid).toList()
        );
    }

}
