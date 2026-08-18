package ch.vexis.backend.order.repository;

import ch.vexis.backend.order.Order;
import ch.vexis.backend.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {
    Optional<Order> findByUuid(UUID uuid);
    List<Order> findByUser(User user);

}
