// objective: Working with Arrays and Collections
// key: A
// expect: output
// > bac cba
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Q34 {
    record Product(String name, int price) {
    }

    static String names(List<Product> products) {
        StringBuilder text = new StringBuilder();
        for (Product product : products) {
            text.append(product.name());
        }
        return text.toString();
    }

    public static void main(String[] args) {
        List<Product> list = new ArrayList<>(List.of(new Product("b", 2), new Product("a", 2), new Product("c", 1)));
        list.sort(Comparator.comparingInt(Product::price).thenComparing(Product::name).reversed());
        String first = names(list);
        list.sort(Comparator.comparingInt(Product::price).thenComparing(Product::name, Comparator.reverseOrder()));
        System.out.println(first + " " + names(list));
    }
}
