// expect: output
// > rejected: stock must not be negative
// > 0
public class Trap05Fixed {
    static class Item {
        private int stock;

        public void setStock(int stock) {
            if (stock < 0) {
                throw new IllegalArgumentException("stock must not be negative");
            }
            this.stock = stock;
        }

        public int getStock() {
            return stock;
        }
    }

    public static void main(String[] args) {
        Item item = new Item();
        try {
            item.setStock(-5);
        } catch (IllegalArgumentException e) {
            System.out.println("rejected: " + e.getMessage());
        }
        System.out.println(item.getStock());
    }
}
