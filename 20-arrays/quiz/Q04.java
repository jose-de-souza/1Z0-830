// expect: throws java.lang.NullPointerException
// > 3 0 3
public class Q04 {
    public static void main(String[] args) {
        int[][] grid = new int[3][];
        grid[0] = new int[2];
        grid[1] = new int[] {4, 5, 6};
        System.out.println(grid.length + " " + grid[0][1] + " " + grid[1].length);
        System.out.println(grid[2].length);
    }
}
