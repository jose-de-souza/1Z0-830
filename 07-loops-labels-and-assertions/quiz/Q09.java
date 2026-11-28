// expect: output
// > 35
public class Q09 {
    public static void main(String[] args) {
        int count = 0;
        for (int i = 1; i <= 3; i++) {
            int j = i;
            while (j < 4) {
                j += i;
                count++;
            }
            do {
                count += 10;
            } while (j++ < 4);
        }
        System.out.println(count);
    }
}
