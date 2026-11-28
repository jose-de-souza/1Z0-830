// expect: does not compile
// message: incompatible types: possible lossy conversion from long to int
public class Trap01 {
    public static void main(String[] args) {
        int cents = Math.round(1999.5);
        System.out.println(cents);
    }
}
