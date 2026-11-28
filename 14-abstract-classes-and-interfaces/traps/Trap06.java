// expect: does not compile
// message: cannot assign a value to static final variable MAX
public class Trap06 {
    interface Limits {
        int MAX = 10;
    }

    public static void main(String[] args) {
        Limits.MAX = 20;
        System.out.println(Limits.MAX);
    }
}
