package ecommerce;

import dev.education.jpamini.CascadeType;
import dev.education.jpamini.Column;
import dev.education.jpamini.Entity;
import dev.education.jpamini.Enumerated;
import dev.education.jpamini.FetchType;
import dev.education.jpamini.GeneratedValue;
import dev.education.jpamini.Id;
import dev.education.jpamini.JoinColumn;
import dev.education.jpamini.ManyToOne;
import dev.education.jpamini.OneToMany;
import dev.education.jpamini.Table;
import dev.education.jpamini.Version;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "PURCHASE_ORDER")
public record PurchaseOrder(
        @Id @GeneratedValue @Column Long id,
        @ManyToOne(targetEntity = Customer.class) @JoinColumn(name = "CUSTOMER_ID") Long customerId,
        @Enumerated @Column(length = 20) OrderStatus status,
        @Enumerated @Column(length = 20) PaymentStatus paymentStatus,
        @Column(length = 30) String shippingMethod,
        @Column(columnDefinition = "DECIMAL(12, 2)") BigDecimal subtotal,
        @Column(columnDefinition = "DECIMAL(12, 2)") BigDecimal shipping,
        @Column(columnDefinition = "DECIMAL(12, 2)") BigDecimal total,
        @Column LocalDateTime createdAt,
        @Version @Column Integer version,
        @OneToMany(targetEntity = OrderLine.class, mappedBy = "orderId",
                cascade = CascadeType.ALL, fetch = FetchType.EAGER) List<OrderLine> lines) {
    /** The same order, cancelled and with its payment given back. The version is left to the update. */
    public PurchaseOrder cancelled() {
        return new PurchaseOrder(id, customerId, OrderStatus.CANCELLED, PaymentStatus.REFUNDED, shippingMethod,
                subtotal, shipping, total, createdAt, version, lines);
    }
}