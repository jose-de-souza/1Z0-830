import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Supplier;

/** Refers to constructors, of classes and of arrays. */
public class ConstructorReferences {
    static class Order {
        final String id;
        final int quantity;

        Order() {
            this("none", 0);
        }

        Order(String id) {
            this(id, 1);
        }

        Order(String id, int quantity) {
            this.id = id;
            this.quantity = quantity;
        }

        @Override
        public String toString() {
            return id + " x" + quantity;
        }
    }

    public static void main(String[] args) {
        Supplier<Order> noArguments = Order::new;
        Function<String, Order> oneArgument = Order::new;
        BiFunction<String, Integer, Order> twoArguments = Order::new;
        System.out.println(noArguments.get() + ", " + oneArgument.apply("O-1") + ", "
                + twoArguments.apply("O-2", 5));

        Supplier<List<String>> listMaker = ArrayList::new;
        Function<Integer, List<String>> withCapacity = ArrayList::new;
        Function<String, StringBuilder> builder = StringBuilder::new;
        List<String> list = listMaker.get();
        list.add("x");
        System.out.println(list + " " + withCapacity.apply(100).size() + " " + builder.apply("kb").reverse());

        IntFunction<int[]> intArray = int[]::new;
        IntFunction<Order[]> orderArray = Order[]::new;
        System.out.println(intArray.apply(3).length + " " + orderArray.apply(2)[0]);

        String[] codes = List.of("KB-21", "MS-10").toArray(String[]::new);
        System.out.println(codes.length + " " + codes[1]);
    }
}
