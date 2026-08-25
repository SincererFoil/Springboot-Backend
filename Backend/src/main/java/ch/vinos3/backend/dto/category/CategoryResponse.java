package ch.vinos3.backend.dto.category;

import java.util.UUID;

public record CategoryResponse(

        UUID uuid,

        String name,

        String description,

        String slug,

        String imageUrl
) {
}
