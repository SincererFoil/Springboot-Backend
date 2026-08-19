package ch.vinos3.backend.dto.category;

public record CategoryResponse(

        String name,

        String description,

        String slug,

        String imageUrl
) {
}
