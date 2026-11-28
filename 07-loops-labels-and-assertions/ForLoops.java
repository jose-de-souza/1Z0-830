/** Shows the three parts of a for loop and the enhanced for loop. */
public class ForLoops {
    public static void main(String[] args) {
        for (int i = 0; i < 3; i++) {
            System.out.print(i + " ");
        }
        System.out.println();

        for (int low = 0, high = 4; low < high; low++, high--) {
            System.out.print(low + "-" + high + " ");
        }
        System.out.println();

        int k = 5;
        for (; k > 0; ) {
            System.out.print(k + " ");
            k -= 2;
        }
        System.out.println("| k " + k);

        for (int i = 10; i > 0; i /= 3) {
            System.out.print(i + " ");
        }
        System.out.println();

        int[] prices = {100, 250, 75};
        int total = 0;
        for (int price : prices) {
            total += price;
            price = 0;
        }
        System.out.println(total + " " + prices[0]);

        for (int i = 0; i < prices.length; i++) {
            prices[i] = 0;
        }
        System.out.println(prices[0]);
    }
}
