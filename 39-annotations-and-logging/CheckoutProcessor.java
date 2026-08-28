import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Applies pricing rules while emitting operational diagnostics. */
public final class CheckoutProcessor extends BaseCheckoutProcessor {
    private final Logger logger;
    private final List<PriceRule> rules;

    public CheckoutProcessor(Logger logger, List<PriceRule> rules) {
        this.logger = logger;
        this.rules = List.copyOf(rules);
    }

    @Override
    @BusinessRule("non-negative-total")
    @BusinessRule(value = "audited-checkout", severity = RuleSeverity.WARNING)
    public CheckoutResult process(CheckoutRequest request) {
        logger.log(Level.INFO, "Processing order {0}", request.orderId());
        logger.fine(() -> "Rule count " + rules.size());
        int total = request.subtotalCents();
        try {
            for (PriceRule rule : rules) {
                total = rule.apply(total);
            }
            if (total < 0) {
                throw new IllegalStateException("negative checkout total");
            }
            logger.log(Level.INFO, "Completed order {0} total {1}",
                    new Object[] {request.orderId(), Integer.toString(total)});
            return new CheckoutResult(request.orderId(), total);
        } catch (RuntimeException exception) {
            logger.log(Level.WARNING, "Checkout failed for " + request.orderId(), exception);
            throw exception;
        }
    }

    @Deprecated(since = "39", forRemoval = false)
    public int legacyTotal(int subtotalCents) {
        return subtotalCents;
    }
}