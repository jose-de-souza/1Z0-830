// expect: output
// > 6 317
public class Q05 {
    public static void main(String[] args) {
        int[] stock = {3, 0, 5};
        int total = 0;
        for (int units : stock) {
            if (units == 0) {
                continue;
            }
            units--;
            total += units;
        }
        for (int i = 0; i < stock.length; i++) {
            stock[i] += i;
        }
        System.out.println(total + " " + stock[0] + stock[1] + stock[2]);
    }
}
