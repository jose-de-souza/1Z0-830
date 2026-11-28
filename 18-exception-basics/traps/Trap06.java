// expect: output
// > 2
public class Trap06 {
    @SuppressWarnings("finally")
    static int price() {
        try {
            return 1;
        } finally {
            return 2;
        }
    }

    public static void main(String[] args) {
        System.out.println(price());
    }
}
