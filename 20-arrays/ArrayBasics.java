import java.util.Arrays;

/** Creates arrays in every legal way and shows what a new array contains. */
public class ArrayBasics {
    public static void main(String[] args) {
        int[] quantities = new int[3];
        double[] prices = new double[2];
        boolean[] flags = new boolean[2];
        char[] letters = new char[2];
        String[] names = new String[2];
        System.out.println(Arrays.toString(quantities) + " " + Arrays.toString(prices) + " "
                + Arrays.toString(flags) + " " + (int) letters[0] + " " + Arrays.toString(names));

        int[] listed = {8, 3, 5};
        int[] alsoListed = new int[] {8, 3, 5};
        int[] empty = {};
        System.out.println(listed.length + " " + alsoListed.length + " " + empty.length);

        quantities[0] = 7;
        quantities[quantities.length - 1] = 9;
        System.out.println(Arrays.toString(quantities));

        int[] sameArray = quantities;
        sameArray[1] = 100;
        System.out.println(quantities[1] + " " + (sameArray == quantities) + " " + (listed == alsoListed));

        int[] first, second;
        int third[], fourth;
        first = second = third = new int[1];
        fourth = first.length;
        System.out.println(fourth + " " + second.length + " " + third.getClass().getSimpleName());

        int total = 0;
        for (int quantity : listed) {
            total += quantity;
        }
        System.out.println(total);
    }
}
