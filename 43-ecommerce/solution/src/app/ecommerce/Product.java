package ecommerce;

import dev.education.jpamini.Column;
import dev.education.jpamini.Entity;
import dev.education.jpamini.GeneratedValue;
import dev.education.jpamini.Id;
import dev.education.jpamini.JoinColumn;
import dev.education.jpamini.ManyToOne;
import dev.education.jpamini.Table;
import dev.education.jpamini.Version;
import java.math.BigDecimal;

@Entity
@Table(name = "PRODUCT")
public record Product(
        @Id @GeneratedValue @Column Long id,
        @Column(length = 24, unique = true) String sku,
        @Column(length = 120) String name,
        @Column(length = 600) String description,
        @ManyToOne(targetEntity = Category.class) @JoinColumn(name = "CATEGORY_ID") Long categoryId,
        @Column(columnDefinition = "DECIMAL(12, 2)") BigDecimal price,
        @Column Integer stock,
        @Column Boolean active,
        @Version @Column Integer version) {

    public Product withStock(int nextStock) {
        return new Product(id, sku, name, description, categoryId, price, nextStock, active, version);
    }

    public Product withPrice(BigDecimal nextPrice) {
        return new Product(id, sku, name, description, categoryId, nextPrice, stock, active, version);
    }

    public Product inactive() {
        return new Product(id, sku, name, description, categoryId, price, stock, false, version);
    }
}