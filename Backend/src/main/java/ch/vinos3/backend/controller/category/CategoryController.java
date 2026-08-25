package ch.vinos3.backend.controller.category;

import ch.vinos3.backend.service.CategoryService;
import ch.vinos3.backend.category.Category;
import ch.vinos3.backend.dto.category.CategoryResponse;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public List<CategoryResponse> getAllCategories() {

        return categoryService.getAllActiveCategories().stream()
                .map(this::toResponse)
                .toList();

    }

    @GetMapping("/{uuid}")
    public CategoryResponse getCategory(@PathVariable UUID uuid) {
        Category category = categoryService.getCategoryById(uuid);

        if (!category.isActive()) {
            throw new IllegalArgumentException("Category is not Active");
        }

        return toResponse(category);
    }

    @GetMapping("/slug/{slug}")
    public CategoryResponse getCategoryBySlug(@PathVariable String slug) {
        Category category = categoryService.getCategoryBySlug(slug);

        if (!category.isActive()) {
            throw new IllegalArgumentException("Category is not active");
        }

        return toResponse(category);

    }


    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getUuid(),
                category.getName(),
                category.getSlug(),
                category.getDescription(),
                category.getImageUrl()
        );
    }

}
