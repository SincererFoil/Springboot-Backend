package ch.vinos3.backend.dto.product.admin;

import jakarta.validation.constraints.NotBlank;

public record StockRequest(

        @NotBlank
        int amount
) {
}
