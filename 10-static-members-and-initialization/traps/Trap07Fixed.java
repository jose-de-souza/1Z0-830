// expect: output
// > 20
public class Trap07Fixed {
    static int base = 10;
    static int total = twiceBase();

    static int twiceBase() {
        return base * 2;
    }

    public static void main(String[] args) {
        System.out.println(total);
    }
}
