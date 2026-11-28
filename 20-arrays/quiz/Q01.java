// expect: output
// > 1 null2 false 0.0
public class Q01 {
    public static void main(String[] args) {
        int[] counts = new int[3];
        String[] names = new String[2];
        boolean[] flags = new boolean[1];
        double[] prices = new double[1];
        counts[1]++;
        System.out.println(counts[0] + counts[1] + " " + names[0] + names.length + " " + flags[0] + " " + prices[0]);
    }
}
