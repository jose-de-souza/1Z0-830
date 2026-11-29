package orders.rules;

import orders.model.Line;
import orders.pricing.spi.Discount;

public class BulkDiscount implements Discount {
    @Override
    public int apply(Line line, int cents) {
        return line.quantity() >= 3 ? cents * 90 / 100 : cents;
    }
}
