// objective: Using Object-Oriented Concepts in Java
// key: A
// expect: output
// > 220 215 10
public class Q08 {
    interface Priced {
        int RATE = 10;

        int cents();

        default int withTax() {
            return cents() + tax(cents());
        }

        private int tax(int cents) {
            return cents * RATE / 100;
        }

        static Priced of(int cents) {
            return () -> cents;
        }
    }

    record Book(int cents) implements Priced {
        @Override
        public int withTax() {
            return Priced.super.withTax() - 5;
        }
    }

    public static void main(String[] args) {
        Priced plain = Priced.of(200);
        Priced book = new Book(200);
        System.out.println(plain.withTax() + " " + book.withTax() + " " + Priced.RATE);
    }
}
