package ch.vinos3.backend.controller.winetype;

import ch.vinos3.backend.dto.winetype.WineTypeResponse;
import ch.vinos3.backend.product.type.WineType;
import ch.vinos3.backend.service.WineTypeService;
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
                wineType.getUuid(),
                wineType.getName(),
                wineType.getDescription()
        );
    }
}
