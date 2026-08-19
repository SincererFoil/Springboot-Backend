package ch.vinos3.backend.dto.product.admin;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record UpdateProductRequest(

        @NotBlank
        String name,

        @NotBlank
        String slug,

        String description,

        String shortDescription,

        @NotNull
        @Positive
        BigDecimal price,

        @DecimalMin("0")
        @DecimalMax("100")
        BigDecimal discountPercent,

        @Positive
        int stock,

        @NotBlank
        String producer,

        @NotBlank
        String country,

        String region,

        @NotNull
        UUID wineTypeUuid,

        @NotBlank
        String imageUrl,

        List<UUID> categoryUuids

) {
}
