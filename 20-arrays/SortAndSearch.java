import java.util.Arrays;

/** Sorts arrays and searches them. */
public class SortAndSearch {
    public static void main(String[] args) {
        int[] quantities = {8, 3, 5, 1};
        Arrays.sort(quantities);
        System.out.println(Arrays.toString(quantities));

        String[] codes = {"kb", "MS", "10", "Kb", "9", "KB"};
        Arrays.sort(codes);
        System.out.println(Arrays.toString(codes));

        int[] sorted = {10, 20, 30, 40};
        System.out.println(Arrays.binarySearch(sorted, 10) + " " + Arrays.binarySearch(sorted, 40));
        System.out.println(Arrays.binarySearch(sorted, 5) + " " + Arrays.binarySearch(sorted, 25)
                + " " + Arrays.binarySearch(sorted, 50));

        int result = Arrays.binarySearch(sorted, 25);
        int insertAt = -result - 1;
        System.out.println("25 belongs at index " + insertAt);

        int[] part = {9, 7, 5, 3, 1};
        Arrays.sort(part, 1, 4);
        System.out.println(Arrays.toString(part));
    }
}
