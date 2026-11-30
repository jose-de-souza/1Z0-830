package audit;

import stock.internal.Counter;

public class Peek {
    public static void main(String[] args) {
        System.out.println(Counter.count("KB-21") + " " + Counter.class.getModule().isNamed() + " "
                + (Counter.class.getModule() == Peek.class.getModule()));
    }
}
