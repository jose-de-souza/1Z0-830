package ecommerce;

import dev.education.springmini.Component;
import java.math.BigDecimal;

/** A payment provider for the test: it takes every payment and gives nothing back. */
@Component
public final class RefusingGateway implements PaymentGateway {
    public RefusingGateway() {
    }

    @Override
    public void capture(BigDecimal amount) {
    }

    @Override
    public void refund(BigDecimal amount) {
        throw new PaymentDeclinedException("Refund refused: " + amount);
    }
}
