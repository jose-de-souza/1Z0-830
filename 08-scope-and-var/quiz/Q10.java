// expect: output
// > -4 2 0
public class Q10 {
    static String trace(int n) {
        String result = "";
        int x = n;
        {
            int y = x * 2;
            x += y;
        }
        for (int y = 0; y < 2; y++) {
            x += y;
        }
        if (x > 5) {
            int z = x;
            x = z % 5;
        } else {
            int z = -x;
            x = z;
        }
        return result + x;
    }

    public static void main(String[] args) {
        System.out.println(trace(1) + " " + trace(2) + " " + trace(3));
    }
}
