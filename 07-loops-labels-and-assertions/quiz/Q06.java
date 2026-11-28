// expect: does not compile
// message: unreachable statement
// message: 1 error
public class Q06 {
    static int find(int[] values, int target) {
        for (int i = 0; i < values.length; i++) {
            if (values[i] == target) {
                return i;
            } else {
                continue;
            }
            System.out.println("checked " + i);
        }
        return -1;
    }

    public static void main(String[] args) {
        System.out.println(find(new int[] {4, 8, 15}, 8));
    }
}
