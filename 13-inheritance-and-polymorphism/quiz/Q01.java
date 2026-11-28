// expect: output
// > Bf Bi B1 B0 Sf Si S0
public class Q01 {
    static class Base {
        int a = log("Bf ");

        {
            log("Bi ");
        }

        Base() {
            this(1);
            log("B0 ");
        }

        Base(int x) {
            log("B1 ");
        }
    }

    static class Sub extends Base {
        int b = log("Sf ");

        Sub() {
            log("S0 ");
        }

        {
            log("Si ");
        }
    }

    static int log(String text) {
        System.out.print(text);
        return 0;
    }

    public static void main(String[] args) {
        new Sub();
        System.out.println();
    }
}
