// expect: output
// > 200 500
public class Trap06Fixed {
    public static void main(String[] args) {
        int[] prices = {100, 250};
        for (int i = 0; i < prices.length; i++) {
            prices[i] *= 2;
        }
        System.out.println(prices[0] + " " + prices[1]);
    }
}
