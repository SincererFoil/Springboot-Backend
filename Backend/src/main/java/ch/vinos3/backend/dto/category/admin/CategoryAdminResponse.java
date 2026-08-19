package ch.vinos3.backend.dto.category.admin;

import java.util.Date;
import java.util.UUID;

public record CategoryAdminResponse(

        UUID uuid,

        String name,

        String slug,

        String description,

        String imageUrl,

        Date createdAt,

        boolean isActive

) {
}
