import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntUnaryOperator;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

/** Applies injected promotion behaviors to cart lines. */
public final class PromotionEngine {
    private final Predicate<CartItem> eligible;
    private final ToIntFunction<CartItem> subtotal;
    private final IntUnaryOperator discount;
    private final Function<CartItem, String> label;
    private final Supplier<String> campaign;
    private final Consumer<String> audit;

    public PromotionEngine(
            Predicate<CartItem> eligible,
            ToIntFunction<CartItem> subtotal,
            IntUnaryOperator discount,
            Function<CartItem, String> label,
            Supplier<String> campaign,
            Consumer<String> audit) {
        this.eligible = eligible;
        this.subtotal = subtotal;
        this.discount = discount;
        this.label = label;
        this.campaign = campaign;
        this.audit = audit;
    }

    public int discountedTotal(List<CartItem> items) {
        int total = 0;
        audit.accept("Campaign: " + campaign.get());
        for (CartItem item : items) {
            int lineSubtotal = subtotal.applyAsInt(item);
            if (eligible.test(item)) {
                int discounted = discount.applyAsInt(lineSubtotal);
                audit.accept("Applied: " + label.apply(item) + " " + lineSubtotal
                        + "->" + discounted);
                total += discounted;
            } else {
                audit.accept("Skipped: " + label.apply(item));
                total += lineSubtotal;
            }
        }
        return total;
    }
}