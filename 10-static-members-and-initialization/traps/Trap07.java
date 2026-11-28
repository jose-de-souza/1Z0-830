// expect: output
// > 0
public class Trap07 {
    static int total = twiceBase();
    static int base = 10;

    static int twiceBase() {
        return base * 2;
    }

    public static void main(String[] args) {
        System.out.println(total);
    }
}
