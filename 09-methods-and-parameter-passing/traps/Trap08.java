// expect: output
// > long
public class Trap08 {
    static String reserve(long units) {
        return "long";
    }

    static String reserve(Integer units) {
        return "Integer";
    }

    public static void main(String[] args) {
        System.out.println(reserve(5));
    }
}
