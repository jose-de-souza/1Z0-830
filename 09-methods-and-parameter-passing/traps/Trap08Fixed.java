// expect: output
// > Integer
public class Trap08Fixed {
    static String reserve(long units) {
        return "long";
    }

    static String reserve(Integer units) {
        return "Integer";
    }

    public static void main(String[] args) {
        System.out.println(reserve(Integer.valueOf(5)));
    }
}
