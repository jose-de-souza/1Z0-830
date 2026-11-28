// expect: output
// > Long
public class Trap09Fixed {
    static String reserve(Long units) {
        return "Long";
    }

    public static void main(String[] args) {
        System.out.println(reserve(5L));
    }
}
