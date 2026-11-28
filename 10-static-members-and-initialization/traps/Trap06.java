// expect: does not compile
// message: illegal forward reference
public class Trap06 {
    static int total = base * 2;
    static int base = 10;

    public static void main(String[] args) {
        System.out.println(total);
    }
}
