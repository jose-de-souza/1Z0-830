// expect: does not compile
// message: cannot infer type for local variable supplier
public class Trap06 {
    public static void main(String[] args) {
        var supplier = null;
        System.out.println(supplier);
    }
}
