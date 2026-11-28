// expect: does not compile
// message: variable total is already defined in method main
public class Trap02 {
    public static void main(String[] args) {
        int total = 10;
        for (int i = 0; i < 2; i++) {
            int total = i;
            System.out.println(total);
        }
    }
}
