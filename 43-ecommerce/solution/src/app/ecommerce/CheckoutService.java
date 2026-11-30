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

    /**
     * Three kinds of writes in one transaction: the order, the stock of every product on it, and
     * last the refund. If the refund is refused, the order stays paid and the stock stays sold.
     */
    @Override
    @Transactional
    public PurchaseOrder cancel(long orderId) {
        PurchaseOrder order = orders.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        if (order.status() == OrderStatus.SHIPPED || order.status() == OrderStatus.CANCELLED) {
            throw new IllegalArgumentException("Order " + orderId + " is " + order.status() + " and cannot be cancelled");
        }
        PurchaseOrder cancelled = orders.update(order.cancelled());
        for (OrderLine line : order.lines()) {
            // Read through the repository, not through CatalogService: a product that was
            // deactivated after the sale still gets its stock back.
            Product product = catalog.product(line.productId()).orElseThrow();
            catalog.save(product.withStock(product.stock() + line.quantity()));
        }
        payments.refund(order.total());
        return cancelled;
    }

    @Override
    public List<PurchaseOrder> orders() { return orders.findAll(); }

    private static BigDecimal shippingFee(String method, CustomerTier tier, BigDecimal subtotal) {
        if (tier == CustomerTier.GOLD || subtotal.compareTo(new BigDecimal("75.00")) >= 0) return BigDecimal.ZERO.setScale(2);
        return method.equalsIgnoreCase("EXPRESS") ? new BigDecimal("14.90") : new BigDecimal("6.90");
    }
}