// expect: does not compile
// message: stock has private access in Item
public class Trap04 {
    public static void main(String[] args) {
        Item item = new Item();
        item.stock = -5;
        System.out.println(item.stock);
    }
}

class Item {
    private int stock;
}
