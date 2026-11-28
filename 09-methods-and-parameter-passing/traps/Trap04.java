// expect: does not compile
// message: method price(int) is already defined
public class Trap04 {
    static int price(int units) {
        return units * 250;
    }

    static long price(int quantity) {
        return quantity * 250L;
    }

    public static void main(String[] args) {
        System.out.println(price(2));
    }
}
