package audit;

import stock.api.Stock;
import stock.internal.Counter;

public class Peek {
    public static void main(String[] args) {
        System.out.println(Counter.count("KB-21") + " " + Stock.class.getModule().isNamed() + " "
                + (Stock.class.getModule() == Peek.class.getModule()));
    }
}
