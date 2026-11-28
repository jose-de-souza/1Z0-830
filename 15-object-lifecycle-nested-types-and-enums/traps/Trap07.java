// expect: does not compile
// message: enum classes may not be instantiated
public class Trap07 {
    enum Status { NEW, PAID }

    public static void main(String[] args) {
        Status status = new Status();
        System.out.println(status);
    }
}
