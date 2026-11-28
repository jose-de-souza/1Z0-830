// expect: output
// > P
public class Trap09Fixed {
    enum Status {
        NEW("N"), PAID("P");

        final String code;

        Status(String code) {
            this.code = code;
        }
    }

    public static void main(String[] args) {
        System.out.println(Status.PAID.code);
    }
}
