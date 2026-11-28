// expect: does not compile
// message: modifier public not allowed here
public class Trap09 {
    enum Status {
        NEW("N"), PAID("P");

        final String code;

        public Status(String code) {
            this.code = code;
        }
    }

    public static void main(String[] args) {
        System.out.println(Status.PAID.code);
    }
}
