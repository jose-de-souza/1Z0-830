// expect: does not compile
// message: int[] b = new int[];
// message: int[] d = new int[2] {1, 2};
// message: int[][] f = new int[][3];
// message: 3 errors
public class Q03 {
    public static void main(String[] args) {
        int[] a = new int[0];
        int[] b = new int[];
        int[] c = {1, 2, };
        int[] d = new int[2] {1, 2};
        int e[] = new int[] {};
        int[][] f = new int[][3];
        int[][] g = new int[3][];
        System.out.println(a.length + c.length + e.length + g.length);
    }
}
