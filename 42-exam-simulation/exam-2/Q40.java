// objective: Controlling Program Flow
// key: E
// expect: output
// > 012|06 3
public class Q40 {
    public static void main(String[] args) {
        String text = "";
        int i = 0;
        do {
            text += i;
        } while (i++ < 2);
        for (int a = 0, b = 6; a < b; a += 2, b--) {
            if (a == 2) {
                continue;
            }
            text += "|" + a + b;
        }
        System.out.println(text + " " + i);
    }
}
