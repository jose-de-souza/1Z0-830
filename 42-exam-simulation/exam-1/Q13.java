// objective: Using Object-Oriented Concepts in Java
// key: A
// expect: output
// > long long Integer varargs
public class Q13 {
    static String price(long value) {
        return "long";
    }

    static String price(Integer value) {
        return "Integer";
    }

    static String price(int... value) {
        return "varargs";
    }

    public static void main(String[] args) {
        short s = 4;
        System.out.println(price(s) + " " + price(4) + " " + price(Integer.valueOf(4)) + " " + price());
    }
}
