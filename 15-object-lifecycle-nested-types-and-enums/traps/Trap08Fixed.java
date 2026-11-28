// expect: output
// > PAID
public class Trap08Fixed {
    enum Status { NEW, PAID }

    public static void main(String[] args) {
        Status status = Status.valueOf("paid".toUpperCase());
        System.out.println(status);
    }
}
