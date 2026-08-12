package ch.vexis.backend.product;

import ch.vexis.backend.product.type.WineType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RepositoryRestResource(exported = false)
public interface ProductRepository extends JpaRepository<Product, UUID> {

    Optional<Product> findByName(String name);

    List<Product> findByWineType(WineType wineType);

    Optional<Product> findBySlug(String slug);

    List<Product> findByActiveTrue();

    List<Product> findByCategoriesUuid(UUID categoryUuid);

    List<Product> findByWineTypeAndActiveTrue(WineType wineType);

    List<Product> findByNameContainingIgnoreCase(String name);
}