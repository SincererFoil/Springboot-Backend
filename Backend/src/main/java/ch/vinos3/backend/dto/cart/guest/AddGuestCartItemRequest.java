package ch.vinos3.backend.dto.cart.guest;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record AddGuestCartItemRequest(

        @NotNull
        UUID productUuid,

        @Positive
        int amount

) {
}
