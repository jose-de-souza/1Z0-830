package orders.pricing;

import java.util.List;
import java.util.ServiceLoader;
import orders.model.Line;
import orders.pricing.internal.Rounding;
import orders.pricing.spi.Discount;

public class Calculator {
    private Calculator() {
    }

    public static int total(List<Line> lines) {
        int total = 0;
        for (Line line : lines) {
            int price = line.subtotal();
            for (Discount discount : ServiceLoader.load(Discount.class)) {
                price = discount.apply(line, price);
            }
            total += price;
        }
        return Rounding.toTen(total);
    }
}
