package ecommerce;

import java.util.List;

public interface CheckoutOperations {
    PurchaseOrder checkout(long customerId, long productId, int quantity, String shippingMethod);

    List<PurchaseOrder> orders();

    /**
     * Declared here because the controller holds a proxy that implements this interface and
     * nothing else: a method that is only in CheckoutService could not be called through it,
     * and so could not run in a transaction.
     */
    PurchaseOrder cancel(long orderId);
}