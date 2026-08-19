package ch.vinos3.backend.controller.winetype;


import ch.vinos3.backend.dto.winetype.admin.UpdateWineTypeRequest;
import ch.vinos3.backend.dto.winetype.admin.CreateWineTypeRequest;
import ch.vinos3.backend.dto.winetype.admin.WineTypeAdminResponse;
import ch.vinos3.backend.product.type.WineType;
import ch.vinos3.backend.service.WineTypeService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@AllArgsConstructor
@RequestMapping("/api/v1/admin/wine-types")
public class AdminWineTypeController {

    private final WineTypeService wineTypeService;

    @GetMapping
    public List<WineTypeAdminResponse> getAllWineTypes() {
        return wineTypeService.getAllWineTypes()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{uuid}")
    public WineTypeAdminResponse getWineType(@PathVariable UUID uuid) {
        return toResponse(wineTypeService.getWineTypeById(uuid));
    }

    @PostMapping
    public void createWineType(@Valid @RequestBody CreateWineTypeRequest request) {
        wineTypeService.createWineType(
                request.name(),
                request.description()
        );
    }

    @PutMapping("/{uuid}")
    public void updateWineType(@PathVariable UUID uuid, @Valid @RequestBody UpdateWineTypeRequest request) {
        wineTypeService.updateWineType(
                uuid,
                request.name(),
                request.description()
        );
    }

    @PatchMapping("/{uuid}/activate")
    public void activateWineType(@PathVariable UUID uuid) {
        wineTypeService.activateWineType(uuid);
    }

    @PatchMapping("/{uuid}/deactivate")
    public void deactivateWineType(@PathVariable UUID uuid) {
        wineTypeService.deactivateWineType(uuid);
    }






    private WineTypeAdminResponse toResponse(WineType wineType) {
        return new WineTypeAdminResponse(
                wineType.getUuid(),
                wineType.getName(),
                wineType.getDescription(),
                wineType.isActive()
        );
    }

}
