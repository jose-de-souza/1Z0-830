// expect: does not compile
// message: local variables referenced from an inner class must be final or effectively final
public class Trap05 {
    interface Counter {
        int next();
    }

    public static void main(String[] args) {
        int count = 0;
        Counter counter = new Counter() {
            @Override
            public int next() {
                return count++;
            }
        };
        System.out.println(counter.next());
    }
}
