// expect: output
// > close finally 1 111
public class Q09 {
    static int total = 0;

    static class Counter implements AutoCloseable {
        void add(int amount) {
            total += amount;
        }

        @Override
        public void close() {
            total += 10;
            System.out.print("close ");
        }
    }

    static int run() {
        try (Counter counter = new Counter()) {
            counter.add(1);
            return total;
        } finally {
            total += 100;
            System.out.print("finally ");
        }
    }

    public static void main(String[] args) {
        int returned = run();
        System.out.println(returned + " " + total);
    }
}
