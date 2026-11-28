// expect: does not compile
// message: incompatible types: int cannot be converted to Long
public class Trap09 {
    public static void main(String[] args) {
        Long total = 21;
        System.out.println(total);
    }
}
