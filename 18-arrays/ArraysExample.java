import java.util.Arrays;
/** Demonstrates array algorithms, copying, comparison, and ragged arrays. */
public class ArraysExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
        * was sent to another method.
     */
	public static void main(String[] args) {
        int[] scores = {7, 3, 7, 1};
		Arrays.sort(scores); // Mutates the same array object into ascending order.
		System.out.println(Arrays.toString(scores) + " length=" + scores.length);

        int found = Arrays.binarySearch(scores, 3);
        int missing = Arrays.binarySearch(scores, 5);
        int insertionPoint = -missing - 1;
        int duplicateMatch = Arrays.binarySearch(scores, 7);
        System.out.println("search 3=" + found + " search 5=" + missing
                + " insertionPoint=" + insertionPoint);
        System.out.println("duplicate 7 matched index=" + duplicateMatch
                + " (any matching index is valid)");

        int[] longerCopy = Arrays.copyOf(scores, 6);
        int[] middleCopy = Arrays.copyOfRange(scores, 1, 3); // End index is exclusive.
        int[] filled = new int[4];
        Arrays.fill(filled, 9);
        System.out.println("copyOf=" + Arrays.toString(longerCopy));
        System.out.println("copyOfRange=" + Arrays.toString(middleCopy));
        System.out.println("fill=" + Arrays.toString(filled));

        int[] sameScores = {1, 3, 7, 7};
        int[] otherScores = {1, 4, 7, 7};
        System.out.println("equals=" + Arrays.equals(scores, sameScores));
        System.out.println("compare=" + Arrays.compare(scores, otherScores));
        System.out.println("mismatch=" + Arrays.mismatch(scores, otherScores));

        int[][] ragged = {{1, 2, 3}, {4}, {5, 6}};
        int[][] sameRagged = {{1, 2, 3}, {4}, {5, 6}};
        System.out.println("deepEquals=" + Arrays.deepEquals(ragged, sameRagged));
        System.out.println("deepToString=" + Arrays.deepToString(ragged));
        System.out.println("row lengths=" + ragged[0].length + ","
                + ragged[1].length + "," + ragged[2].length);
	}
}