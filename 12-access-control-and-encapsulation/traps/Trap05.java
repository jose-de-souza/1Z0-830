// expect: output
// > -5
public class Trap05 {
    static class Item {
        public int stock;
    }

    public static void main(String[] args) {
        Item item = new Item();
        item.stock = -5;
        System.out.println(item.stock);
    }
}
