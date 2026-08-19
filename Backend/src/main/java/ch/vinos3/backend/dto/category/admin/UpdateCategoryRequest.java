package ch.vinos3.backend.dto.category.admin;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record UpdateCategoryRequest(


        @NotBlank
        String name,


        String description,

        @NotBlank
        String slug,


        String imageUrl

) {
}
