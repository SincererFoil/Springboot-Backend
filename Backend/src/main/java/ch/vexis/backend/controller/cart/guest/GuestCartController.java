package ch.vexis.backend.controller.cart.guest;

import ch.vexis.backend.cart.guest.GuestCart;
import ch.vexis.backend.dto.cart.guest.GuestCartItemResponse;
import ch.vexis.backend.dto.cart.guest.GuestCartResponse;
import ch.vexis.backend.service.GuestCartService;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/guest")
public class GuestCartController {

    private final GuestCartService guestCartService;

    @PostMapping
    public GuestCartResponse createCart() {
        String token = guestCartService.createCart();
        return new GuestCartResponse(
                token,
                List.of(),
                0,
                BigDecimal.ZERO
        );
    }

    @


}
