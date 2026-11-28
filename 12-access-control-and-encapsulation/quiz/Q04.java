// expect: output
// > false 12 0
public class Q04 {
    static class Account {
        private int cents;

        Account(int cents) {
            this.cents = cents;
        }

        boolean richerThan(Account other) {
            return cents > other.cents;
        }

        void take(Account other) {
            cents += other.cents;
            other.cents = 0;
        }

        int cents() {
            return cents;
        }
    }

    public static void main(String[] args) {
        Account a = new Account(5);
        Account b = new Account(7);
        System.out.print(a.richerThan(b) + " ");
        a.take(b);
        System.out.println(a.cents() + " " + b.cents());
    }
}
