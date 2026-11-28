package shop.stock;

public class StockItem {
    private int units;

    public StockItem(int units) {
        this.units = units;
    }

    public int units() {
        return units;
    }

    void receive(int quantity) {
        units += quantity;
    }

    protected void adjust(int difference) {
        units += difference;
    }
}
