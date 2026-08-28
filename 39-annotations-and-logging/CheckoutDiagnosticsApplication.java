import java.lang.reflect.Method;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Demonstrates annotation metadata and deterministic JUL configuration. */
public final class CheckoutDiagnosticsApplication {
    private CheckoutDiagnosticsApplication() {
    }

    public static void main(String[] args) throws NoSuchMethodException {
        Logger logger = Logger.getLogger("store.checkout.unit39");
        logger.setUseParentHandlers(false);
        logger.setLevel(Level.ALL);
        var handler = new CollectingLogHandler();
        handler.setLevel(Level.INFO);
        handler.setFormatter(new DeterministicLogFormatter());
        logger.addHandler(handler);

        PriceRule shipping = subtotal -> Math.addExact(subtotal, 500);
        var framework = new RuntimeCheckoutFramework();
        var processor = new CheckoutProcessor(logger, List.of(shipping));
        CheckoutResult result = framework.run(
            processor, new CheckoutRequest("O-1301", 2500));
        try {
            framework.run(
                new CheckoutProcessor(logger, List.of(subtotal -> -1)),
                new CheckoutRequest("O-1302", 1000));
        } catch (IllegalStateException exception) {
            System.out.println("Failure propagated: " + exception.getMessage());
        }

        StoreComponent component = CheckoutProcessor.class.getAnnotation(StoreComponent.class);
        Method method = CheckoutProcessor.class.getMethod("process", CheckoutRequest.class);
        BusinessRule[] rules = method.getAnnotationsByType(BusinessRule.class);
        List<String> generatedRules = GeneratedBusinessRuleIndex.rules();
        List<String> runtimeRules = new RuntimeBusinessRuleRegistry()
            .discover(CheckoutProcessor.class);
        System.out.println("Annotations: component=" + component.value()
                + " inherited=" + CheckoutProcessor.class.isAnnotationPresent(StoreComponent.class));
        System.out.println("Rules: " + rules[0].value() + "/" + rules[0].severity()
                + ", " + rules[1].value() + "/" + rules[1].severity());
        System.out.println("Processing: generated=" + generatedRules
            + " runtime=" + runtimeRules
            + " equal=" + generatedRules.equals(runtimeRules));
        System.out.println("Result: " + result);
        System.out.println("Logs: " + handler.messages());
    }
}