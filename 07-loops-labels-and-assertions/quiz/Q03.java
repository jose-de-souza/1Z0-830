// expect: output
// > 00 10 11 20
public class Q03 {
    public static void main(String[] args) {
        String out = "";
        outer:
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                if (col > row) {
                    continue outer;
                }
                if (row == 2 && col == 1) {
                    break outer;
                }
                out += row + "" + col + " ";
            }
            out += "| ";
        }
        System.out.println(out.strip());
    }
}
