import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.IntFunction;

/** Runs all method-reference forms in an order import workflow. */
public final class OrderReferenceApplication {
    private OrderReferenceApplication() {
    }

    public static void main(String[] args) {
        Function<String, OrderRequest> parseRow = OrderRequestParser::parse;
        BiFunction<String, Integer, OrderRequest> parseFields = OrderRequestParser::parse;
        Function<OrderRequest, String> summarize = OrderRequest::summary;
        BiPredicate<OrderRequest, Integer> hasMinimum = OrderRequest::hasMinimumQuantity;

        var labeler = new OrderLabeler("IMPORT");
        Function<String, String> addLabel = labeler::label;
        BiFunction<String, Integer, OrderRequest> construct = OrderRequest::new;
        IntFunction<OrderRequest[]> newArray = OrderRequest[]::new;

        OrderRequest parsed = parseRow.apply("O-100:2");
        OrderRequest fallback = parseFields.apply("O-101", 3);
        OrderRequest constructed = construct.apply("O-102", 4);
        OrderRequest[] batch = newArray.apply(2);
        batch[0] = parsed;

        System.out.println("Parsed row: " + summarize.apply(parsed));
        System.out.println("Parsed fields: " + summarize.apply(fallback));
        System.out.println("Bound label: " + addLabel.apply(summarize.apply(parsed)));
        System.out.println("Minimum 2: " + hasMinimum.test(parsed, 2));
        System.out.println("Constructed: " + summarize.apply(constructed));
        System.out.println("Array: " + batch.length + "/" + batch[1]);
    }
}