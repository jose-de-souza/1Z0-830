// expect: output
// > 12 5 2
public class Q03 {
    public static void main(String[] args) {
        int stock = 5;
        int sold = stock++ + ++stock;
        stock = stock--;
        int left = stock-- - --stock;
        System.out.println(sold + " " + stock + " " + left);
    }
}
