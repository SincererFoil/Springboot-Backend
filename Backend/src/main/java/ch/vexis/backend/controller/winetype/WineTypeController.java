package ch.vexis.backend.controller.winetype;

import ch.vexis.backend.dto.winetype.WineTypeResponse;
import ch.vexis.backend.dto.winetype.admin.WineTypeAdminResponse;
import ch.vexis.backend.product.type.WineType;
import ch.vexis.backend.service.WineTypeService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/wine-types")
public class WineTypeController {

    private final WineTypeService wineTypeService;

    @GetMapping
    public List<WineTypeResponse> getAllWineTypes() {
        return wineTypeService.getAllActiveWineTypes()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/name/{name}")
    public WineTypeResponse getWineTypeByName(@PathVariable String name) {
        return toResponse(wineTypeService.getWineTypeByName(name));
    }

    @GetMapping("/{uuid}")
    public WineTypeResponse getWineTypeByUuid(@PathVariable UUID uuid) {
        return toResponse(wineTypeService.getWineTypeById(uuid));
    }

    private WineTypeResponse toResponse(WineType wineType) {
        return new WineTypeResponse(
                wineType.getName(),
                wineType.getDescription()
        );
    }
}
