// expect: does not compile
// message: for (int x = 0; x < 2; x++) {
// message: while (count) {
// message: for (String letter : "abc") {
// message: 3 errors
public class Q04 {
    public static void main(String[] args) {
        int x = 0;
        int count = 3;
        for (int x = 0; x < 2; x++) {
            count++;
        }
        for (int i = 0, j = 5; i < j; i++, j--) {
            count++;
        }
        while (count) {
            count--;
        }
        for (;;) {
            break;
        }
        for (String letter : "abc") {
            count++;
        }
        do x++; while (x < 3);
        System.out.println(x + count);
    }
}
