package ship.data.model;

public class Parcel {
    public String code = "P-1";
    private int grams = 500;

    public Parcel() {
    }

    public String label() {
        return code + " " + grams + " g";
    }

    private int half() {
        return grams / 2;
    }
}
