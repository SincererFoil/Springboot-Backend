package ch.vinos3.backend.dto.product.admin;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record ProductAdminResponse(

        UUID uuid,

        String name,

        String slug,

        String description,

        String shortDescription,

        BigDecimal price,

        BigDecimal discountPercent,

        BigDecimal finalPrice,

        int stock,

        boolean active,

        String producer,

        String country,

        String region,

        UUID wineTypeUuid,

        String wineTypeName,

        String imageUrl,

        List<UUID> categoryUuids
) {
}
