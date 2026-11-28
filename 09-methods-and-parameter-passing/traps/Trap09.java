// expect: does not compile
// message: int cannot be converted to Long
public class Trap09 {
    static String reserve(Long units) {
        return "Long";
    }

    public static void main(String[] args) {
        System.out.println(reserve(5));
    }
}
