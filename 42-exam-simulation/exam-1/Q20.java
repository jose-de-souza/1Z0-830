// objective: Using Object-Oriented Concepts in Java
// key: D
// expect: output
// > [X]1true
public class Q20 {
    record Item(String sku, int count) {
        Item {
            sku = sku.strip();
            if (count < 1) {
                throw new IllegalArgumentException("count");
            }
        }

        Item(String sku) {
            this(sku, 1);
        }
    }

    public static void main(String[] args) {
        Item item = new Item(" X ");
        System.out.println("[" + item.sku() + "]" + item.count() + item.equals(new Item("X", 1)));
    }
}
