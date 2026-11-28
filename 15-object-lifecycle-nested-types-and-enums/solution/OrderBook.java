// expect: output
// > false true true
// > Order[O-1, Ada, NEW] O-1:N:can cancel
// > Order[O-1, Ada, SHIPPED] O-1:S:final
// > 1 3
import java.util.Objects;

/** Model solution of the practice lab. */
public class OrderBook {
    enum Status {
        NEW("N", true), PAID("P", true), SHIPPED("S", false);

        private final String code;
        private final boolean cancellable;

        Status(String code, boolean cancellable) {
            this.code = code;
            this.cancellable = cancellable;
        }

        String code() {
            return code;
        }

        boolean cancellable() {
            return cancellable;
        }
    }

    static final class Order {
        private final String id;
        private final String customer;
        private Status status = Status.NEW;

        Order(String id, String customer) {
            this.id = Objects.requireNonNull(id);
            this.customer = customer;
        }

        void advance() {
            status = switch (status) {
                case NEW -> Status.PAID;
                case PAID, SHIPPED -> Status.SHIPPED;
            };
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Order order && id.equals(order.id);
        }

        @Override
        public int hashCode() {
            return id.hashCode();
        }

        @Override
        public String toString() {
            return "Order[" + id + ", " + customer + ", " + status + "]";
        }

        final class Summary {
            String text() {
                return id + ":" + status.code() + ":" + (status.cancellable() ? "can cancel" : "final");
            }
        }
    }

    public static void main(String[] args) {
        Order first = new Order("O-1", "Ada");
        Order sameId = new Order("O-1", "Grace");
        Order.Summary summary = first.new Summary();

        System.out.println((first == sameId) + " " + first.equals(sameId) + " "
                + (first.hashCode() == sameId.hashCode()));
        System.out.println(first + " " + summary.text());
        first.advance();
        first.advance();
        System.out.println(first + " " + summary.text());
        System.out.println(Status.valueOf("PAID").ordinal() + " " + Status.values().length);
    }
}
