// expect: does not compile
// message: incompatible types: possible lossy conversion from double to int
public class Trap06 {
    public static void main(String[] args) {
        var total = 10;
        total = 10.5;
        System.out.println(total);
    }
}
