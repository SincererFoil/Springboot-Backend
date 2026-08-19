package ch.vinos3.backend.cart.guest;

import java.util.UUID;

public record GuestCartItem(

        UUID uuid,

        int amount

) {
}
