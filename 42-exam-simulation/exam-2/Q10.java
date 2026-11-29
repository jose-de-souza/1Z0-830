// objective: Handling Date, Time, Text, Numeric and Boolean Values
// key: D
// expect: output
// > -56 true true 4.5 -3
public class Q10 {
    public static void main(String[] args) {
        byte small = 100;
        small += 100;
        int big = Integer.MAX_VALUE;
        big++;
        long product = 1_000_000 * 3_000;
        double half = 5 / 2 + 5 / 2.0;
        int cut = (int) -3.9;
        System.out.println(small + " " + (big == Integer.MIN_VALUE) + " " + (product < 0) + " " + half + " " + cut);
    }
}
