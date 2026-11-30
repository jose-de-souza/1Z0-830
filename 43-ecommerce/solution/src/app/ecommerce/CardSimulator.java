package ecommerce;

import dev.education.springmini.Component;
import java.math.BigDecimal;

/**
 * Stands in for a payment provider. It has one rule, so that a declined payment can be
 * produced on purpose: no card pays more than 500.00.
 */
@Component
public final class CardSimulator implements PaymentGateway {
    static final BigDecimal LIMIT = new BigDecimal("500.00");

    public CardSimulator() {
    }

    @Override
    public void capture(BigDecimal amount) {
        if (amount.compareTo(LIMIT) > 0) {
            throw new PaymentDeclinedException("Payment declined: " + amount + " is above the card limit of " + LIMIT);
        }
    }

    /** The simulator gives every amount back. */
    @Override
    public void refund(BigDecimal amount) {
    }
}
