package ecommerce;

import dev.education.jpamini.Column;
import dev.education.jpamini.Entity;
import dev.education.jpamini.GeneratedValue;
import dev.education.jpamini.Id;
import dev.education.jpamini.JoinColumn;
import dev.education.jpamini.ManyToOne;
import dev.education.jpamini.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "ORDER_LINE")
public record OrderLine(
        @Id @GeneratedValue @Column Long id,
        @ManyToOne(targetEntity = PurchaseOrder.class) @JoinColumn(name = "ORDER_ID") Long orderId,
        @ManyToOne(targetEntity = Product.class) @JoinColumn(name = "PRODUCT_ID") Long productId,
        @Column(length = 24) String sku,
        @Column(length = 120) String productName,
        @Column(columnDefinition = "DECIMAL(12, 2)") BigDecimal unitPrice,
        @Column Integer quantity,
        @Column(columnDefinition = "DECIMAL(12, 2)") BigDecimal lineTotal) {
}