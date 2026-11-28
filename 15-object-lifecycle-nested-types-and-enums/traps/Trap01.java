// expect: output
// > false
public class Trap01 {
    static class Money {
        final long cents;

        Money(long cents) {
            this.cents = cents;
        }

        public boolean equals(Money other) {
            return cents == other.cents;
        }
    }

    public static void main(String[] args) {
        Object first = new Money(500);
        Object second = new Money(500);
        System.out.println(first.equals(second));
    }
}
