package shop.stock;

public class Restock {
    public void deliver(StockItem item, int quantity) {
        item.receive(quantity);
        Audit.note("delivered " + quantity);
    }
}
