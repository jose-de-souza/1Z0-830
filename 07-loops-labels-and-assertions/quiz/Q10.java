// expect: output
// > ace 4 3
public class Q10 {
    public static void main(String[] args) {
        String out = "";
        for (char c = 'a'; c <= 'e'; c += 2) {
            out += c;
        }
        int n = 0;
        for (;;) {
            if (++n > 3) {
                break;
            }
        }
        long loops = 0;
        for (byte b = 125; b > 0; b++) {
            loops++;
        }
        System.out.println(out + " " + n + " " + loops);
    }
}
