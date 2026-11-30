package ecommerce;

import dev.education.springmini.Service;
import dev.education.springmini.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public final class CheckoutService implements CheckoutOperations {
    private final CatalogRepository catalog;
    private final CustomerRepository customers;
    private final OrderRepository orders;
    private final PaymentGateway payments;

    public CheckoutService(CatalogRepository catalog, CustomerRepository customers, OrderRepository orders,
            PaymentGateway payments) {
        this.catalog = catalog;
        this.customers = customers;
        this.orders = orders;
        this.payments = payments;
    }

    @Override
    @Transactional
    public PurchaseOrder checkout(long customerId, long productId, int quantity, String shippingMethod) {
        if (quantity < 1 || quantity > 25) throw new IllegalArgumentException("Quantity must be between 1 and 25");
        Customer customer = customers.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + customerId));
        Product product = catalog.product(productId).filter(Product::active)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));
        if (product.stock() < quantity) throw new IllegalArgumentException("Insufficient stock for " + product.name());

        BigDecimal subtotal = product.price().multiply(BigDecimal.valueOf(quantity));
        BigDecimal shipping = shippingFee(shippingMethod, customer.tier(), subtotal);
        PurchaseOrder order = orders.save(new PurchaseOrder(null, customerId, OrderStatus.PAID,
                PaymentStatus.CAPTURED, shippingMethod.toUpperCase(Locale.ROOT), subtotal, shipping,
                subtotal.add(shipping), LocalDateTime.now(), 0, List.of()));
        OrderLine line = orders.save(new OrderLine(null, order.id(), product.id(), product.sku(), product.name(),
                product.price(), quantity, subtotal));
        catalog.save(product.withStock(product.stock() - quantity));
        // Last, so that no money is taken for an order that could not be stored. If the payment
        // is declined, the exception leaves this method and the three writes above are rolled back.
        payments.capture(order.total());
        return new PurchaseOrder(order.id(), order.customerId(), order.status(), order.paymentStatus(),
                order.shippingMethod(), order.subtotal(), order.shipping(), order.total(), order.createdAt(),
                order.version(), List.of(line));
    }

    @Override
    public List<PurchaseOrder> orders() { return orders.findAll(); }

    private static BigDecimal shippingFee(String method, CustomerTier tier, BigDecimal subtotal) {
        if (tier == CustomerTier.GOLD || subtotal.compareTo(new BigDecimal("75.00")) >= 0) return BigDecimal.ZERO.setScale(2);
        return method.equalsIgnoreCase("EXPRESS") ? new BigDecimal("14.90") : new BigDecimal("6.90");
    }
}