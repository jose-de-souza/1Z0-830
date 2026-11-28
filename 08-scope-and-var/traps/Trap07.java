// expect: does not compile
// message: 'var' is not allowed here
public class Trap07 {
    static var limit = 5;

    public static void main(String[] args) {
        System.out.println(limit);
    }
}
