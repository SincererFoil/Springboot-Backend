package ch.vexis.backend.controller.category;

import ch.vexis.backend.category.Category;
import ch.vexis.backend.dto.category.CategoryResponse;
import ch.vexis.backend.dto.category.admin.CategoryAdminResponse;
import ch.vexis.backend.dto.category.admin.CreateCategoryRequest;
import ch.vexis.backend.dto.category.admin.UpdateCategoryRequest;
import ch.vexis.backend.service.CategoryService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/admin/categories")
public class AdminCategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public List<CategoryAdminResponse> getAllCategories()  {
       return categoryService.getAllCategories().stream().map(this::toResponse).toList();
    }

    @GetMapping("/{uuid}")
    public CategoryAdminResponse getCategory(@PathVariable UUID uuid) {
        return toResponse(categoryService.getCategoryById(uuid));
    }

    @PostMapping
    public void createCategory(@Valid @RequestBody CreateCategoryRequest request) {
        categoryService.createCategory(
                request.name(),
                request.slug(),
                request.description(),
                request.imageUrl()
        );
    }

    @PutMapping("/{uuid}")
    public void updateCategory(@PathVariable UUID uuid, @Valid @RequestBody UpdateCategoryRequest request) {

        categoryService.updateCategory(
                uuid,
                request.name(),
                request.slug(),
                request.description(),
                request.imageUrl()
        );
    }

    @DeleteMapping("/{uuid}")
    public void deleteCategory(@PathVariable UUID uuid) {
        categoryService.deleteCategory(uuid);
    }

    @PatchMapping("/{uuid}/activate")
    public void activateCategory(@PathVariable UUID uuid) {
        categoryService.activateCategory(uuid);
    }

    @PatchMapping("/{uuid}/deactivate")
    public void deactivateCategory(@PathVariable UUID uuid) {
        categoryService.deactivateCategory(uuid);
    }


    private CategoryAdminResponse toResponse(Category category) {
        return new CategoryAdminResponse(
                category.getUuid(),
                category.getName(),
                category.getSlug(),
                category.getDescription(),
                category.getImageUrl(),
                category.getCreatedAt(),
                category.isActive()
        );
    }
}
