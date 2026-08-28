import java.util.ArrayList;
import java.util.List;

/** Runs deque scheduling and generic transfer scenarios. */
public final class FulfillmentGenericsApplication {
    private FulfillmentGenericsApplication() {
    }

    public static void main(String[] args) {
        var queue = new FulfillmentWorkQueue();
        var standardOne = new FulfillmentJob("O-1101", 1);
        var standardTwo = new FulfillmentJob("O-1102", 2);
        var urgent = new FulfillmentJob("O-1100", 9);
        queue.schedule(standardOne);
        queue.schedule(standardTwo);
        queue.expedite(urgent);

        System.out.println("Queue: next=" + queue.next().orderId()
                + " tail=" + queue.lastScheduled().orderId()
                + " remaining=" + queue.snapshot());

        var history = new FulfillmentHistory();
        history.record("PACKED");
        history.record("LABELED");
        System.out.println("History: undo=" + history.undo()
                + " latest=" + history.latest());

        List<FulfillmentJob> firstWave = List.of(standardOne, urgent);
        List<FulfillmentJob> secondWave = List.of(standardTwo);
        List<FulfillmentJob> combined = GenericTransfers.combine(firstWave, secondWave);
        List<Object> audit = new ArrayList<>();
        GenericTransfers.copy(combined, audit);
        System.out.println("Generics: combined=" + combined.size()
                + " audit=" + audit.size()
                + " greatest=" + GenericTransfers.greatest(combined).orderId());
        System.out.println("Numbers: total="
                + GenericTransfers.total(List.of(1250, 499L, 2.5)));

        System.out.println("Empty: poll=" + queue.next()
                + "/" + queue.next()
                + " peek=" + queue.lastScheduled());
    }
}