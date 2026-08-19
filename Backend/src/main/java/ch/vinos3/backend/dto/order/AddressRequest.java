package ch.vinos3.backend.dto.order;

import jakarta.validation.constraints.NotBlank;

public record AddressRequest(

        @NotBlank
        String street,

        @NotBlank
        String houseNumber,

        @NotBlank
        String postalCode,

        @NotBlank
        String city,

        @NotBlank
        String country
) {
}
