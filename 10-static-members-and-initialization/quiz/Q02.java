// expect: output
// > 1 2 11 1 11 11
public class Q02 {
    static class Order {
        static int count;
        int id;
        final int snapshot;

        Order() {
            id = ++count;
            snapshot = count;
        }
    }

    public static void main(String[] args) {
        Order a = new Order();
        Order b = new Order();
        Order c = new Order();
        a.count = 10;
        Order d = new Order();
        System.out.println(a.id + " " + b.id + " " + d.id + " " + a.snapshot + " " + Order.count + " " + c.count);
    }
}
