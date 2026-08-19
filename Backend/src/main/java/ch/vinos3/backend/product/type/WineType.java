package ch.vinos3.backend.product.type;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "wine_types")
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WineType {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID uuid;

    @Column(unique = true, nullable = false)
    private String name;

    private String description;

    private boolean active;

}
