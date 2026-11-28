// expect: output
// > 500
public class Trap04Fixed {
    static int price(int units) {
        return units * 250;
    }

    static long price(long quantity) {
        return quantity * 250L;
    }

    public static void main(String[] args) {
        System.out.println(price(2));
    }
}
