package ch.vinos3.backend.product;

import ch.vinos3.backend.category.Category;
import ch.vinos3.backend.product.type.WineType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID uuid;

    @Column(unique = true, nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String slug;

    private String description;

    private String shortDescription;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(precision = 5, scale = 2)
    private BigDecimal discountPercent;

    @Column(nullable = false)
    private int stock;

    @Column(nullable = false)
    private boolean active;

    @Column(nullable = false)
    private String producer;

    @Column(nullable = false)
    private String country;

    private String region;

    @ManyToOne
    @JoinColumn(name = "wine_type_id", nullable = false)
    private WineType wineType;

    @Column(nullable = false)
    private String imageUrl;

    private Date createdAt;

    private Date updatedAt;

    @Builder.Default
    @ManyToMany
    @JoinTable(name = "product_categories", joinColumns = @JoinColumn(name = "product_uuid"), inverseJoinColumns = @JoinColumn(name = "category_uuid"))
    private List<Category> categories = new ArrayList<>();

    public BigDecimal getFinalPrice() {
        if (discountPercent == null || discountPercent.compareTo(BigDecimal.ZERO) <= 0) {
            return price;
        }

        BigDecimal discount = price.multiply(discountPercent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        return price.subtract(discount).setScale(2, RoundingMode.HALF_UP);
    }

    @PrePersist
    public void prePersist() {
        Date now = new Date();

        createdAt = now;
        updatedAt = now;
        active = true;

        if (discountPercent == null) {
            discountPercent = BigDecimal.ZERO;
        }
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = new Date();
    }
}