package ch.vinos3.backend.service;

import ch.vinos3.backend.category.Category;
import ch.vinos3.backend.category.Category;
import ch.vinos3.backend.category.CategoryRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@AllArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public void createCategory(String name, String slug, String description, String imageURL) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Category name cant be null or empty!");
        }

        if (slug == null || slug.isBlank()) {
            throw new IllegalArgumentException("Category slug cant be null or empty!");
        }

        if (categoryRepository.findByName(name).isPresent()) {
            throw new IllegalArgumentException("Category already exists!");
        }

        if (categoryRepository.findBySlug(slug).isPresent()) {
            throw new IllegalArgumentException("Category slug already exists!");
        }

        Category category = Category.builder()
                .name(name)
                .slug(slug)
                .description(description)
                .imageUrl(imageURL)
                .build();

        categoryRepository.save(category);
    }

    public void updateCategory(UUID uuid, String name, String slug, String description, String imageURL) {

        Category category = getCategoryById(uuid);

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Category name cant be null or empty!");
        }

        if (slug == null || slug.isBlank()) {
            throw new IllegalArgumentException("Category slug cant be null or empty!");
        }

        if (!Objects.equals(name, category.getName())) {

            if (categoryRepository.findByName(name).isPresent()) {
                throw new IllegalArgumentException("Category already exists!");
            }

            category.setName(name);
        }

        if (!Objects.equals(slug, category.getSlug())) {

            if (categoryRepository.findBySlug(slug).isPresent()) {
                throw new IllegalArgumentException("Category slug already exists!");
            }

            category.setSlug(slug);
        }

        if (!Objects.equals(description, category.getDescription())) {
            category.setDescription(description);
        }

        if (!Objects.equals(imageURL, category.getImageUrl())) {
            category.setImageUrl(imageURL);
        }

        categoryRepository.save(category);
    }

    public Category getCategoryById(UUID uuid) {
        return categoryRepository.findById(uuid)
                .orElseThrow(() -> new IllegalArgumentException("Category does not exist!"));
    }

    public Category getCategoryByName(String name) {
        return categoryRepository.findByName(name)
                .orElseThrow(() -> new IllegalArgumentException("Category does not exist!"));
    }

    public Category getCategoryBySlug(String slug) {
        return categoryRepository.findBySlug(slug)
                .orElseThrow(() -> new IllegalArgumentException("Category does not exist!"));
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public List<Category> getAllActiveCategories() {
        return categoryRepository.findAll()
                .stream()
                .filter(Category::isActive)
                .toList();
    }

    public void deleteCategory(UUID uuid) {

        Category category = getCategoryById(uuid);

        categoryRepository.delete(category);
    }

    public void activateCategory(UUID uuid) {

        Category category = getCategoryById(uuid);

        if (category.isActive()) {
            throw new IllegalArgumentException("Category is already active!");
        }

        category.setActive(true);

        categoryRepository.save(category);
    }

    public void deactivateCategory(UUID uuid) {

        Category category = getCategoryById(uuid);

        if (!category.isActive()) {
            throw new IllegalArgumentException("Category is already deactivated!");
        }

        category.setActive(false);

        categoryRepository.save(category);
    }

    public boolean existsByName(String name) {
        return categoryRepository.findByName(name).isPresent();
    }

    public boolean existsBySlug(String slug) {
        return categoryRepository.findBySlug(slug).isPresent();
    }
}