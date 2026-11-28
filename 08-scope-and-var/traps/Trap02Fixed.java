// expect: output
// > 0
// > 1
public class Trap02Fixed {
    public static void main(String[] args) {
        int total = 10;
        for (int i = 0; i < 2; i++) {
            int step = i;
            System.out.println(step);
        }
    }
}
