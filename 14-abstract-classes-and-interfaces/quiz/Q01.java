// expect: output
// > P C c1:card
public class Q01 {
    abstract static class Payment {
        final String reference;

        Payment(String reference) {
            this.reference = reference;
            System.out.print("P ");
        }

        abstract String method();

        String summary() {
            return reference + ":" + method();
        }
    }

    static class Card extends Payment {
        Card() {
            super("c1");
            System.out.print("C ");
        }

        @Override
        String method() {
            return "card";
        }
    }

    public static void main(String[] args) {
        Payment payment = new Card();
        System.out.println(payment.summary());
    }
}
