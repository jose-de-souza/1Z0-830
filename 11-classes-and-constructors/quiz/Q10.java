// expect: output
// > ab 17 92
public class Q10 {
    static class Order {
        final StringBuilder note;
        final int[] sizes;

        Order(StringBuilder note, int[] sizes) {
            this.note = note;
            this.sizes = sizes.clone();
        }
    }

    public static void main(String[] args) {
        StringBuilder note = new StringBuilder("a");
        int[] sizes = {1, 2};
        Order order = new Order(note, sizes);
        note.append("b");
        sizes[0] = 9;
        order.sizes[1] = 7;
        System.out.println(order.note + " " + order.sizes[0] + order.sizes[1] + " " + sizes[0] + sizes[1]);
    }
}
