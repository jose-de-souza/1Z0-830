/** One pricing adjustment used during checkout. */
@FunctionalInterface
public interface PriceRule {
    int apply(int subtotalCents);
}