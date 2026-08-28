import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntUnaryOperator;
import java.util.function.Predicate;

/** Composes checkout promotion lambdas and runs them through the engine. */
public final class PromotionApplication {
    private PromotionApplication() {
    }

    public static void main(String[] args) {
        int minimumSubtotal = 1_000;
        Predicate<CartItem> hasQuantity = item -> item.quantity() > 0;
        Predicate<CartItem> reachesMinimum = item -> item.subtotalCents() >= minimumSubtotal;
        Predicate<CartItem> publicItem = item -> !item.memberOnly();
        Predicate<CartItem> eligible = hasQuantity.and(reachesMinimum).and(publicItem);

        IntUnaryOperator tenPercentOff = cents -> cents * 90 / 100;
        Function<CartItem, String> skuLabel = item -> item.sku().toUpperCase();
        Function<String, String> bracket = text -> "[" + text + "]";
        Function<CartItem, String> formattedLabel = skuLabel.andThen(bracket);

        List<String> auditLines = new ArrayList<>();
        Consumer<String> storeAudit = line -> auditLines.add(line);
        Consumer<String> printAudit = line -> System.out.println(line);

        var engine = new PromotionEngine(
                eligible,
                item -> item.subtotalCents(),
                tenPercentOff,
                formattedLabel,
                () -> "CART10",
                storeAudit.andThen(printAudit));

        List<CartItem> items = List.of(
                new CartItem("kb-21", 600, 2, false),
                new CartItem("ms-10", 400, 1, false),
                new CartItem("vip-1", 2_000, 1, true));
        System.out.println("Total: " + engine.discountedTotal(items));
        System.out.println("Audit count: " + auditLines.size());
        System.out.println("Rejected count: " + items.stream().filter(eligible.negate()).count());
    }
}