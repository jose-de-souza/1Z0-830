// expect: output
// >   stored pen
// >   stored ink
import java.lang.reflect.Proxy;

public class Trap07 {
    interface Orders {
        void place(String item);

        void placeAll(String... items);
    }

    static class OrderService implements Orders {

        @Override
        public void place(String item) {
            System.out.println("  stored " + item);
        }

        @Override
        public void placeAll(String... items) {
            for (String item : items) {
                this.place(item);
            }
        }
    }

    public static void main(String[] args) {
        OrderService service = new OrderService();
        Orders proxy = (Orders) Proxy.newProxyInstance(Orders.class.getClassLoader(), new Class<?>[] {Orders.class},
                (self, method, arguments) -> {
                    if (!method.getName().equals("place")) {
                        return method.invoke(service, arguments);
                    }
                    System.out.println("begin");
                    Object result = method.invoke(service, arguments);
                    System.out.println("commit");
                    return result;
                });
        proxy.placeAll("pen", "ink");
    }
}
