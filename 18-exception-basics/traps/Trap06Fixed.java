// expect: output
// > cleaning up, then 1
public class Trap06Fixed {
    static int price() {
        try {
            return 1;
        } finally {
            System.out.print("cleaning up, then ");
        }
    }

    public static void main(String[] args) {
        System.out.println(price());
    }
}
