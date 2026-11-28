// expect: does not compile
// message: unreported exception Exception; must be caught or declared to be thrown
// message: 1 error
public class Q08 {
    static class Ledger implements AutoCloseable {
        void post(int cents) {
            System.out.println("posted " + cents);
        }

        @Override
        public void close() throws Exception {
            System.out.println("closed");
        }
    }

    public static void main(String[] args) {
        try (Ledger ledger = new Ledger()) {
            ledger.post(500);
        } finally {
            System.out.println("finally");
        }
    }
}
