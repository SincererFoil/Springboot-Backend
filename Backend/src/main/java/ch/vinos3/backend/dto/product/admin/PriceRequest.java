package ch.vinos3.backend.dto.product.admin;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record PriceRequest(

        @NotBlank
        @Min(0)
        BigDecimal price
) {
}
