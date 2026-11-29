package orders.app;

import java.util.List;
import orders.model.Line;
import orders.pricing.Calculator;

public class Main {
    public static void main(String[] args) {
        List<Line> lines = List.of(new Line("KB-21", 3, 1405), new Line("MS-10", 1, 900));
        Module app = Main.class.getModule();
        Module pricing = Calculator.class.getModule();
        System.out.println(Calculator.total(lines));
        System.out.println(app.canRead(Line.class.getModule()) + " " + pricing.isExported("orders.pricing.internal")
                + " " + pricing.isExported("orders.pricing.spi") + " " + app.getDescriptor().requires().size());
    }
}
