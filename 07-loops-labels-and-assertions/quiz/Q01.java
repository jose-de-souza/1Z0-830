// expect: output
// > 8 6 8
public class Q01 {
    public static void main(String[] args) {
        int i = 0;
        int j = 10;
        int sum = 0;
        for (; i < j; i += 2, j--) {
            if (i == 4) {
                continue;
            }
            sum += i;
        }
        System.out.println(i + " " + j + " " + sum);
    }
}
