// expect: does not compile
// message: int quantity = 1;
// message: int box = 3;
// message: int last = i;
// message: 3 errors
public class Q02 {
    static void check(int quantity) {
        int quantity = 1;
        for (int i = 0; i < 2; i++) {
            int step = i;
        }
        for (int i = 0; i < 2; i++) {
            int step = i * 2;
        }
        {
            int crate = 1;
        }
        int box = 2;
        {
            int box = 3;
        }
        int last = i;
    }

    public static void main(String[] args) {
        check(5);
    }
}
