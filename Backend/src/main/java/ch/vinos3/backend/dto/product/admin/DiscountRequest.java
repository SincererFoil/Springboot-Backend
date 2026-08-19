package ch.vinos3.backend.dto.product.admin;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record DiscountRequest(
        @NotBlank
        @Min(0)
        @Max(100)
        BigDecimal discount
) {
}
