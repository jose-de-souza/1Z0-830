package ecommerce;

import java.math.BigDecimal;

/** The one thing checkout needs from a payment provider. */
public interface PaymentGateway {
    /** Takes the amount from the customer, or throws PaymentDeclinedException. */
    void capture(BigDecimal amount);
}
