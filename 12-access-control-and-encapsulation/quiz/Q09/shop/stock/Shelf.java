package shop.stock;

public class Shelf {
    private final int size;

    Shelf(int size) {
        this.size = size;
    }

    public static Shelf of(int size) {
        return new Shelf(size);
    }

    public int size() {
        return size;
    }
}
