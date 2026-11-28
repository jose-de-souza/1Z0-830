// expect: output
// > 17 ab
public class Q05 {
    static final class Order {
        private final int[] sizes;
        private final StringBuilder note;

        Order(int[] sizes, StringBuilder note) {
            this.sizes = sizes.clone();
            this.note = note;
        }

        int[] sizes() {
            return sizes;
        }

        String note() {
            return note.toString();
        }
    }

    public static void main(String[] args) {
        int[] sizes = {1, 2};
        StringBuilder note = new StringBuilder("a");
        Order order = new Order(sizes, note);
        sizes[0] = 9;
        note.append("b");
        order.sizes()[1] = 7;
        String text = order.note();
        text = text + "c";
        System.out.println(order.sizes()[0] + "" + order.sizes()[1] + " " + order.note());
    }
}
