package orders.pricing.spi;

import orders.model.Line;

public interface Discount {
    int apply(Line line, int cents);
}
