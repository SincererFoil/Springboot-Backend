package ch.vinos3.backend.dto.winetype.admin;

import jakarta.validation.constraints.NotBlank;

public record CreateWineTypeRequest(

        @NotBlank
        String name,


        String description

) {
}
