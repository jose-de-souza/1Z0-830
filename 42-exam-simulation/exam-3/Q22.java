// objective: Controlling Program Flow
// key: A
// expect: output
// > ab2cd3d4
public class Q22 {
    public static void main(String[] args) {
        StringBuilder text = new StringBuilder();
        int i = 0;
        do {
            i++;
            switch (i) {
                case 1:
                    text.append("a");
                    continue;
                case 2:
                    text.append("b");
                    break;
                case 3:
                    text.append("c");
                default:
                    text.append("d");
            }
            text.append(i);
        } while (i < 4);
        System.out.println(text);
    }
}
