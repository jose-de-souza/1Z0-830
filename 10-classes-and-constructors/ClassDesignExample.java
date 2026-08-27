/** Creates an account, validates a deposit, and prints the resulting state. */
public class ClassDesignExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
    * was sent to another method.
     */
    public static void main(String[] args) {
        // Construction validates the opening data before exposing the account reference.
        Account account = new Account("Ada", 20);
        account.deposit(5);
        System.out.println(account.owner() + " has " + account.balance());
    }

    /** Owns account state and protects its balance invariant. */
    static final class Account {
        private final String owner;
        private int balance;

        Account(String owner, int openingBalance) {
            if (openingBalance < 0) throw new IllegalArgumentException("negative balance");
            this.owner = owner;
            balance = openingBalance;
        }

        /** Moves a validated positive amount into the mutable balance. */
        void deposit(int amount) {
            if (amount <= 0) throw new IllegalArgumentException("amount must be positive");
            balance += amount;
        }

        String owner() { return owner; }
        int balance() { return balance; }
    }
}