package ch.vexis.backend.dto.category;

public record CategoryResponse(

        String name,

        String description,

        String slug,

        String imageUrl
) {
}
