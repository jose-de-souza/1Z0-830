// expect: output
// > 4 260 true 14 270
public class Q06 {
    static class Cart {
        int items;
        long cents;

        Cart add(int count, long price) {
            items += count;
            cents += count * price;
            return this;
        }

        Cart copy() {
            Cart copy = new Cart();
            copy.items = items;
            copy.cents = cents;
            return copy;
        }
    }

    public static void main(String[] args) {
        Cart a = new Cart().add(2, 100).add(1, 50);
        Cart b = a.add(1, 10);
        Cart c = a.copy().add(10, 1);
        System.out.println(a.items + " " + a.cents + " " + (a == b) + " " + c.items + " " + c.cents);
    }
}
