package ch.vinos3.backend.service;

import ch.vinos3.backend.product.type.WineType;
import ch.vinos3.backend.product.type.WineType;
import ch.vinos3.backend.product.type.WineTypeRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@AllArgsConstructor
public class WineTypeService {

    private final WineTypeRepository wineTypeRepository;

    public void createWineType(String name, String description) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("WineType name cant be null or empty!");
        }

        if (wineTypeRepository.findByName(name).isPresent()) {
            throw new IllegalArgumentException("WineType already exists!");
        }

        WineType wineType = WineType.builder()
                .name(name)
                .description(description)
                .active(true)
                .build();

        wineTypeRepository.save(wineType);
    }

    public void updateWineType(UUID uuid, String name, String description) {

        WineType wineType = getWineTypeById(uuid);

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("WineType name cant be null or empty!");
        }

        if (!Objects.equals(wineType.getName(), name)) {

            if (wineTypeRepository.findByName(name).isPresent()) {
                throw new IllegalArgumentException("WineType already exists!");
            }

            wineType.setName(name);
        }

        if (!Objects.equals(wineType.getDescription(), description)) {
            wineType.setDescription(description);
        }

        wineTypeRepository.save(wineType);
    }

    public WineType getWineTypeById(UUID uuid) {
        return wineTypeRepository.findById(uuid)
                .orElseThrow(() -> new IllegalArgumentException("WineType does not exist!"));
    }

    public WineType getWineTypeByName(String name) {
        return wineTypeRepository.findByName(name)
                .orElseThrow(() -> new IllegalArgumentException("WineType does not exist!"));
    }

    public List<WineType> getAllWineTypes() {
        return wineTypeRepository.findAll();
    }

    public List<WineType> getAllActiveWineTypes() {
        return wineTypeRepository.findAll()
                .stream()
                .filter(WineType::isActive)
                .toList();
    }

    public void deleteWineType(UUID uuid) {

        WineType wineType = getWineTypeById(uuid);

        wineTypeRepository.delete(wineType);
    }

    public void activateWineType(UUID uuid) {

        WineType wineType = getWineTypeById(uuid);

        if (wineType.isActive()) {
            throw new IllegalArgumentException("WineType is already active!");
        }

        wineType.setActive(true);

        wineTypeRepository.save(wineType);
    }

    public void deactivateWineType(UUID uuid) {

        WineType wineType = getWineTypeById(uuid);

        if (!wineType.isActive()) {
            throw new IllegalArgumentException("WineType is already deactivated!");
        }

        wineType.setActive(false);

        wineTypeRepository.save(wineType);
    }

    public boolean existsByName(String name) {
        return wineTypeRepository.findByName(name).isPresent();
    }
}