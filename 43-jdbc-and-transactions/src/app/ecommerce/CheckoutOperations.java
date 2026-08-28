package ecommerce;

import java.util.List;

public interface CheckoutOperations {
    PurchaseOrder checkout(long customerId, long productId, int quantity, String shippingMethod);

    List<PurchaseOrder> orders();
}