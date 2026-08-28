import java.util.List;
import java.util.concurrent.RecursiveTask;

/** Recursively totals CPU-bound shipment costs over a range. */
@SuppressWarnings("serial")
public final class ShippingCostTask extends RecursiveTask<Integer> {
    private static final int THRESHOLD = 2;

    private final List<Integer> costs;
    private final int startInclusive;
    private final int endExclusive;

    public ShippingCostTask(List<Integer> costs) {
        this(costs, 0, costs.size());
    }

    private ShippingCostTask(
            List<Integer> costs, int startInclusive, int endExclusive) {
        this.costs = costs;
        this.startInclusive = startInclusive;
        this.endExclusive = endExclusive;
    }

    @Override
    protected Integer compute() {
        if (endExclusive - startInclusive <= THRESHOLD) {
            int total = 0;
            for (int index = startInclusive; index < endExclusive; index++) {
                total += costs.get(index);
            }
            return total;
        }

        int middle = (startInclusive + endExclusive) / 2;
        var left = new ShippingCostTask(costs, startInclusive, middle);
        var right = new ShippingCostTask(costs, middle, endExclusive);
        left.fork();
        int rightTotal = right.compute();
        return left.join() + rightTotal;
    }
}