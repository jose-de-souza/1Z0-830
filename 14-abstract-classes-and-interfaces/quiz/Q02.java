// expect: does not compile
// message: private int count = 0;
// message: protected void audit();
// message: final void lock();
// message: 3 errors
public class Q02 {
    interface Shippable {
        int MAX = 10;
        private int count = 0;
        void ship();
        default void pack() { }
        static void info() { }
        private void helper() { }
        protected void audit();
        final void lock();
    }

    public static void main(String[] args) {
        System.out.println(Shippable.MAX);
    }
}
