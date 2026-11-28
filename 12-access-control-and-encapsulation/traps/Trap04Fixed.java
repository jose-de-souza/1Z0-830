// expect: output
// > 5
public class Trap04Fixed {
    public static void main(String[] args) {
        Item item = new Item();
        item.receive(5);
        System.out.println(item.stock());
    }
}

class Item {
    private int stock;

    void receive(int quantity) {
        if (quantity > 0) {
            stock += quantity;
        }
    }

    int stock() {
        return stock;
    }
}
