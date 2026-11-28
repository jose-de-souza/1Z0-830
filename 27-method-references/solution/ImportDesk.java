// expect: output
// > [O-1 x2, O-2 x5, O-3 x1, O-4 x7]
// > [[IMPORT] O-2 x5, [IMPORT] O-4 x7]
// > 4 O-1 O-4 null
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Supplier;

public class ImportDesk {
    record Order(String id, int quantity) {
        static Order parse(String row) {
            String[] fields = row.split(":");
            return new Order(fields[0], Integer.parseInt(fields[1]));
        }

        boolean atLeast(int minimum) {
            return quantity >= minimum;
        }

        String summary() {
            return id + " x" + quantity;
        }
    }

    private final String source;

    ImportDesk(String source) {
        this.source = source;
    }

    String label(String text) {
        return "[" + source + "] " + text;
    }

    static <T, R> List<R> convert(List<T> items, Function<T, R> converter) {
        List<R> result = new ArrayList<>();
        for (T item : items) {
            result.add(converter.apply(item));
        }
        return result;
    }

    public static void main(String[] args) {
        Function<String, Order> parse = Order::parse;
        BiFunction<String, Integer, Order> create = Order::new;
        Function<Order, String> summary = Order::summary;
        BiPredicate<Order, Integer> atLeast = Order::atLeast;
        Function<String, String> label = new ImportDesk("IMPORT")::label;
        Supplier<List<String>> newList = ArrayList::new;
        IntFunction<Order[]> newArray = Order[]::new;

        List<Order> orders = convert(List.of("O-1:2", "O-2:5", "O-3:1"), parse);
        orders.add(create.apply("O-4", 7));
        System.out.println(convert(orders, summary));

        List<String> labels = newList.get();
        Consumer<String> store = labels::add;
        for (Order order : orders) {
            if (atLeast.test(order, 3)) {
                store.accept(summary.andThen(label).apply(order));
            }
        }
        System.out.println(labels);

        Order[] array = orders.toArray(newArray);
        orders.sort((first, second) -> Integer.compare(second.quantity(), first.quantity()));
        System.out.println(array.length + " " + array[0].id() + " " + orders.get(0).id() + " "
                + newArray.apply(2)[1]);
    }
}
