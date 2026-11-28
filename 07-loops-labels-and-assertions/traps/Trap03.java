// expect: does not compile
// message: cannot find symbol
// message: variable i
public class Trap03 {
    public static void main(String[] args) {
        for (int i = 0; i < 3; i++) {
            System.out.print(i);
        }
        System.out.println(" stopped at " + i);
    }
}
