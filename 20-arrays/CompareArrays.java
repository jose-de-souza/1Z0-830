import java.util.Arrays;

/** Compares arrays with ==, equals, Arrays.equals, Arrays.compare and Arrays.mismatch. */
public class CompareArrays {
    public static void main(String[] args) {
        int[] first = {1, 2, 3};
        int[] second = {1, 2, 3};
        System.out.println((first == second) + " " + first.equals(second) + " " + Arrays.equals(first, second));

        System.out.println(Arrays.compare(new int[] {1, 2, 3}, new int[] {1, 2, 3})
                + " " + Arrays.compare(new int[] {1, 2}, new int[] {1, 2, 3})
                + " " + Arrays.compare(new int[] {1, 9}, new int[] {1, 2, 3})
                + " " + Arrays.compare(new int[] {1, 2, 3}, new int[] {1, 5}));
        System.out.println(Arrays.compare(new String[] {"a", "b"}, new String[] {"a", "B"})
                + " " + Arrays.compare(null, new int[0]));

        System.out.println(Arrays.mismatch(new int[] {1, 2, 3}, new int[] {1, 2, 3})
                + " " + Arrays.mismatch(new int[] {1, 2, 3}, new int[] {1, 7, 3})
                + " " + Arrays.mismatch(new int[] {1, 2}, new int[] {1, 2, 3})
                + " " + Arrays.mismatch(new int[] {5}, new int[] {6}));

        int[][] nested = {{1, 2}, {3}};
        int[][] sameContent = {{1, 2}, {3}};
        System.out.println(Arrays.equals(nested, sameContent) + " " + Arrays.deepEquals(nested, sameContent));
    }
}
