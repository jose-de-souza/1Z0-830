// expect: output
// > true
public class Trap01Fixed {
    static class Money {
        final long cents;

        Money(long cents) {
            this.cents = cents;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Money money && cents == money.cents;
        }

        @Override
        public int hashCode() {
            return Long.hashCode(cents);
        }
    }

    public static void main(String[] args) {
        Object first = new Money(500);
        Object second = new Money(500);
        System.out.println(first.equals(second));
    }
}
