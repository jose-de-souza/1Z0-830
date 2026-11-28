// expect: does not compile
// message: cannot infer type for local variable length
// message: method reference needs an explicit target-type
public class Trap02 {
    public static void main(String[] args) {
        var length = String::length;
        System.out.println(length);
    }
}
