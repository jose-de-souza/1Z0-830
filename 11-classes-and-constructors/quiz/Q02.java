// expect: output
// > 6 2 6 true false
public class Q02 {
    static class Item {
        int quantity;

        Item(int quantity) {
            this.quantity = quantity;
        }
    }

    public static void main(String[] args) {
        Item a = new Item(1);
        Item b = a;
        Item c = new Item(1);
        b.quantity++;
        a = c;
        a.quantity += 5;
        System.out.println(a.quantity + " " + b.quantity + " " + c.quantity + " " + (a == c) + " " + (a == b));
    }
}
