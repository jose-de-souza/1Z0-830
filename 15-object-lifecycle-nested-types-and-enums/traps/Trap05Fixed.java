// expect: output
// > 1
public class Trap05Fixed {
    interface Counter {
        int next();
    }

    public static void main(String[] args) {
        Counter counter = new Counter() {
            private int count = 0;

            @Override
            public int next() {
                return count++;
            }
        };
        counter.next();
        System.out.println(counter.next());
    }
}
