package ch.vinos3.backend.dto.winetype.admin;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record UpdateWineTypeRequest(

        @NotBlank
        UUID uuid,

        @NotBlank
        String name,


        String description

) {
}
