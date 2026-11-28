// expect: does not compile
// message: cannot infer type for local variable count
public class Trap05 {
    public static void main(String[] args) {
        var count;
        count = 5;
        System.out.println(count);
    }
}
