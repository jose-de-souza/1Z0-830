// expect: throws java.lang.ClassCastException
import java.lang.reflect.Proxy;

public class Trap08 {
    interface Orders {
        String place(String item);
    }

    static class OrderService implements Orders {
        @Override
        public String place(String item) {
            return "stored " + item;
        }
    }

    public static void main(String[] args) {
        OrderService service = new OrderService();
        Object bean = Proxy.newProxyInstance(Orders.class.getClassLoader(), new Class<?>[] {Orders.class},
                (self, method, arguments) -> method.invoke(service, arguments));
        OrderService orders = (OrderService) bean;
        System.out.println(orders.place("pen"));
    }
}
