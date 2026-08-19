package ch.vinos3.backend.dto.order;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ConfirmOrderCancellationRequest(
        @NotBlank
        @Pattern(regexp = "\\d{6}")
        String code
) {
}
