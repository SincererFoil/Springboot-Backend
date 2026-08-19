package ch.vinos3.backend.dto.category.admin;

import jakarta.validation.constraints.NotBlank;

public record CreateCategoryRequest(

        @NotBlank
        String name,


        String description,

        @NotBlank
        String slug,


        String imageUrl
) {
}
