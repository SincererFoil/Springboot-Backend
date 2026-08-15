package ch.vexis.backend.dto.winetype.admin;

import java.util.Date;
import java.util.UUID;

public record WineTypeAdminResponse(

        UUID uuid,

        String name,

        String description,

        boolean isActive

) {
}
