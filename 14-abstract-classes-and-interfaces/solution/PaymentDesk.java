// expect: output
// > pay-1 | card **** 4242 | 15999
// > PAY-1 paid 15999 cents
// > pay-2 | cash | 500
// > PAY-2 paid 500 cents, no change given
/** Model solution of the practice lab. */
public class PaymentDesk {
    interface Payable {
        long cents();

        String reference();

        default String receipt() {
            return shout(reference()) + " paid " + cents() + " cents";
        }

        static long requirePositive(long cents) {
            if (cents <= 0) {
                throw new IllegalArgumentException("amount must be positive");
            }
            return cents;
        }

        private String shout(String text) {
            return text.strip().toUpperCase();
        }
    }

    abstract static class Payment implements Payable {
        private final String reference;
        private final long cents;

        Payment(String reference, long cents) {
            this.reference = reference;
            this.cents = Payable.requirePositive(cents);
        }

        @Override
        public final String reference() {
            return reference;
        }

        @Override
        public final long cents() {
            return cents;
        }

        abstract String method();

        final String summary() {
            return reference + " | " + method() + " | " + cents;
        }
    }

    static final class CardPayment extends Payment {
        private final String maskedCard;

        CardPayment(String reference, long cents, String maskedCard) {
            super(reference, cents);
            this.maskedCard = maskedCard;
        }

        @Override
        String method() {
            return "card " + maskedCard;
        }
    }

    static final class CashPayment extends Payment {
        CashPayment(String reference, long cents) {
            super(reference, cents);
        }

        @Override
        String method() {
            return "cash";
        }

        @Override
        public String receipt() {
            return super.receipt() + ", no change given";
        }
    }

    public static void main(String[] args) {
        Payment[] payments = {
            new CardPayment("pay-1", 15_999, "**** 4242"),
            new CashPayment("pay-2", 500)
        };
        for (Payment payment : payments) {
            System.out.println(payment.summary());
            Payable payable = payment;
            System.out.println(payable.receipt());
        }
    }
}
