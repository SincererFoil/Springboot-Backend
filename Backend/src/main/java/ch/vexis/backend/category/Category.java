package ch.vexis.backend.category;

import ch.vexis.backend.product.Product;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "category")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID uuid;

    @Column(nullable = false, unique = true)
    private String name;

    private String description;

    @Column(unique = true, nullable = false)
    private String slug;

    private boolean active;

    private Date createdAt;

    private Date updatedAt;

    private String imageUrl;

    @ManyToMany(mappedBy = "categories")
    private List<Product> products;

    @PrePersist
    public void prePersist() {
        Date now = new Date();

        createdAt = now;
        updatedAt = now;
        active = true;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = new Date();
    }


}
