import java.util.Arrays;

/** Copies arrays, whole and in part, and shows what a copy shares with its original. */
public class CopyArrays {
    public static void main(String[] args) {
        int[] original = {8, 3, 5};
        int[] cloned = original.clone();
        cloned[0] = 80;
        System.out.println(Arrays.toString(original) + " " + Arrays.toString(cloned));

        System.out.println(Arrays.toString(Arrays.copyOf(original, 2)) + " "
                + Arrays.toString(Arrays.copyOf(original, 5)) + " "
                + Arrays.toString(Arrays.copyOf(new String[] {"a"}, 2)));

        int[] numbers = {10, 20, 30, 40, 50};
        System.out.println(Arrays.toString(Arrays.copyOfRange(numbers, 1, 3)) + " "
                + Arrays.toString(Arrays.copyOfRange(numbers, 3, 7)) + " "
                + Arrays.toString(Arrays.copyOfRange(numbers, 5, 5)));

        int[] target = new int[5];
        System.arraycopy(numbers, 0, target, 2, 3);
        System.out.println(Arrays.toString(target));

        int[] filled = new int[4];
        Arrays.fill(filled, 2);
        System.out.println(Arrays.toString(filled));

        StringBuilder[] labels = {new StringBuilder("KB")};
        StringBuilder[] copy = labels.clone();
        copy[0].append("-21");
        System.out.println(labels[0] + " " + (labels == copy) + " " + (labels[0] == copy[0]));

        int[][] aisles = {{8, 3}, {5}};
        int[][] shallow = Arrays.copyOf(aisles, aisles.length);
        shallow[0][0] = 99;
        shallow[1] = new int[] {7};
        System.out.println(Arrays.deepToString(aisles));
    }
}
