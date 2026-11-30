// expect: output
// > begin
// >   stored pen
// > commit
// > begin
// >   stored ink
// > commit
import java.lang.reflect.Proxy;

public class Trap07Fixed {
    interface Orders {
        void place(String item);

        void placeAll(String... items);
    }

    static class OrderService implements Orders {
        Orders self = this;

        @Override
        public void place(String item) {
            System.out.println("  stored " + item);
        }

        @Override
        public void placeAll(String... items) {
            for (String item : items) {
                self.place(item);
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
        service.self = proxy;
        proxy.placeAll("pen", "ink");
    }
}
