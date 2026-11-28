// expect: output
// > 27 29 4.0 -25536
public class Q01 {
    public static void main(String[] args) {
        double price = 9.99;
        int quantity = 3;
        int a = (int) price * quantity;
        int b = (int) (price * quantity);
        double c = (int) price / 2;
        short d = (short) 40_000;
        System.out.println(a + " " + b + " " + c + " " + d);
    }
}
