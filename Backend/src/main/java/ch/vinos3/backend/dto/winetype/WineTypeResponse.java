package ch.vinos3.backend.dto.winetype;

import java.util.UUID;

public record WineTypeResponse(

        UUID uuid,

        String name,

        String description
) {
}
