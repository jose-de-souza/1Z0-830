// expect: does not compile
// message: modifier public not allowed here
// message: enum classes may not be instantiated
// message: cannot assign a value to static final variable NEW
// message: 3 errors
public class Q10 {
    enum Status {
        NEW, PAID;

        public Status() {
        }
    }

    public static void main(String[] args) {
        Status a = Status.valueOf("NEW");
        Status b = new Status();
        int c = Status.PAID.ordinal();
        Status.NEW = Status.PAID;
        System.out.println(a + " " + b + " " + c);
    }
}
