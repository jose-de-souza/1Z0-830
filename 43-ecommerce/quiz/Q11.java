// expect: output
// > [ take1 ] [ take2 take2 ]
import java.lang.reflect.Proxy;

public class Q11 {
    interface Stock {
        void take(int units);

        void takeTwice(int units);
    }

    static class Shelf implements Stock {
        @Override
        public void take(int units) {
            System.out.print("take" + units + " ");
        }

        @Override
        public void takeTwice(int units) {
            take(units);
            take(units);
        }
    }

    public static void main(String[] args) {
        Shelf shelf = new Shelf();
        Stock stock = (Stock) Proxy.newProxyInstance(Stock.class.getClassLoader(), new Class<?>[] {Stock.class},
                (proxy, method, arguments) -> {
                    System.out.print("[ ");
                    Object result = method.invoke(shelf, arguments);
                    System.out.print("] ");
                    return result;
                });
        stock.take(1);
        stock.takeTwice(2);
        System.out.println();
    }
}
