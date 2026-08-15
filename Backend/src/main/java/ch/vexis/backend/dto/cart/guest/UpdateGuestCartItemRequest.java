package ch.vexis.backend.dto.cart.guest;

import jakarta.validation.constraints.Positive;

public record UpdateGuestCartItemRequest(

        @Positive
        int amount

) {
}
