package ch.vexis.backend.cart.guest;

import java.util.UUID;

public record GuestCartItem(

        UUID uuid,

        int amount

) {
}
