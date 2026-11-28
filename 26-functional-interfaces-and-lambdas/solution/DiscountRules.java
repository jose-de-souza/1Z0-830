// expect: output
// > CART10 3380 [kb-21=980, ms-10=400, vip-1=2000]
// > 3600 [kb-21=1200, ms-10=400, vip-1=2000]
// > [KB-21] 800 810 true
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntUnaryOperator;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class DiscountRules {
    record Item(String sku, int cents, int quantity, boolean memberOnly) {
        int subtotal() {
            return cents * quantity;
        }
    }

    @FunctionalInterface
    interface Rule {
        int priceOf(Item item);

        default Rule unless(Predicate<Item> exception) {
            return item -> exception.test(item) ? item.subtotal() : priceOf(item);
        }
    }

    static int total(List<Item> items, Rule rule, Consumer<String> audit) {
        int total = 0;
        for (Item item : items) {
            int price = rule.priceOf(item);
            audit.accept(item.sku() + "=" + price);
            total += price;
        }
        return total;
    }

    public static void main(String[] args) {
        int minimum = 1000;
        Predicate<Item> reachesMinimum = item -> item.subtotal() >= minimum;
        Predicate<Item> memberOnly = item -> item.memberOnly();
        Predicate<Item> eligible = reachesMinimum.and(memberOnly.negate());

        IntUnaryOperator tenPercentOff = cents -> cents * 90 / 100;
        IntUnaryOperator minusOneEuro = cents -> cents - 100;
        IntUnaryOperator both = tenPercentOff.andThen(minusOneEuro);

        Rule discount = item -> eligible.test(item) ? both.applyAsInt(item.subtotal()) : item.subtotal();
        Function<Item, String> label = item -> item.sku().toUpperCase();
        Supplier<String> campaign = () -> "CART10";

        List<Item> items = List.of(new Item("kb-21", 600, 2, false), new Item("ms-10", 400, 1, false),
                new Item("vip-1", 2000, 1, true));
        List<String> log = new ArrayList<>();
        Consumer<String> store = line -> log.add(line);

        System.out.println(campaign.get() + " " + total(items, discount, store) + " " + log);
        log.clear();
        System.out.println(total(items, discount.unless(item -> item.quantity() > 1), store) + " " + log);
        System.out.println(label.andThen(text -> "[" + text + "]").apply(items.get(0)) + " "
                + both.applyAsInt(1000) + " " + minusOneEuro.andThen(tenPercentOff).applyAsInt(1000) + " "
                + eligible.negate().test(items.get(2)));
    }
}
