// expect: throws java.lang.IllegalArgumentException
public class Trap08 {
    enum Status { NEW, PAID }

    public static void main(String[] args) {
        Status status = Status.valueOf("paid");
        System.out.println(status);
    }
}
