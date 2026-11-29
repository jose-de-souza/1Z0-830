// objective: Controlling Program Flow
// key: D
// expect: output
// > 7 35 6
public class Q17 {
    public static void main(String[] args) {
        int[] values = {1, 2, 3, 4};
        for (int value : values) {
            value *= 2;
        }
        int sum = 0;
        for (int i = 0; i < values.length; i++) {
            if (values[i] % 2 == 0) {
                values[i]++;
                continue;
            }
            sum += values[i];
        }
        int k = 10;
        while (k-- > 7) {
            sum++;
        }
        System.out.println(sum + " " + values[1] + values[3] + " " + k);
    }
}
