package audit;

import stock.internal.Counter;

public class Peek {
    public static void main(String[] args) {
        System.out.println("internal class reached: " + Counter.count("KB-21"));
        Module module = Counter.class.getModule();
        System.out.println("its module: named=" + module.isNamed());
        System.out.println("same module as Peek: " + (module == Peek.class.getModule()));
    }
}
