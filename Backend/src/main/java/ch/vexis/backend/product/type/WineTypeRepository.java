package ch.vexis.backend.product.type;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.Optional;
import java.util.UUID;

@RepositoryRestResource(exported = false)
public interface WineTypeRepository extends CrudRepository<WineType, UUID> {

    Optional<WineType> findByName(String name);
}
