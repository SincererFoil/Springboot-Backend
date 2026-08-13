package ch.vexis.backend.dto.product;

import jakarta.validation.constraints.NotBlank;

public record StockRequest(

        @NotBlank
        int amount
) {
}
