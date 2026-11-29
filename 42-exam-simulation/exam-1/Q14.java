// objective: Controlling Program Flow
// key: B
// expect: output
// > 3
public class Q14 {
    public static void main(String[] args) {
        int count = 0;
        outer:
        for (int row = 0; row < 4; row++) {
            for (int column = 0; column < 4; column++) {
                if (column == row) {
                    continue outer;
                }
                if (row == 3) {
                    break outer;
                }
                count++;
            }
        }
        System.out.println(count);
    }
}
