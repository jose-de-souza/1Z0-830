// expect: output
// > 100 250
public class Trap06 {
    public static void main(String[] args) {
        int[] prices = {100, 250};
        for (int price : prices) {
            price *= 2;
        }
        System.out.println(prices[0] + " " + prices[1]);
    }
}
