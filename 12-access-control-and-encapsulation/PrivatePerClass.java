/** Shows that private means "this class", not "this object". */
public class PrivatePerClass {
    static class Account {
        private long cents;

        Account(long cents) {
            this.cents = cents;
        }

        boolean holdsMoreThan(Account other) {
            return cents > other.cents;
        }

        void takeAllFrom(Account other) {
            cents += other.cents;
            other.cents = 0;
        }

        long cents() {
            return cents;
        }
    }

    public static void main(String[] args) {
        Account savings = new Account(500);
        Account wallet = new Account(700);

        System.out.println(savings.holdsMoreThan(wallet));
        savings.takeAllFrom(wallet);
        System.out.println(savings.cents() + " " + wallet.cents());
    }
}
