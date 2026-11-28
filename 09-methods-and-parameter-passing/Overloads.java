/** Shows which overload the compiler picks for an argument. */
public class Overloads {
    public static void main(String[] args) {
        byte small = 1;
        char letter = 'a';
        Integer boxed = 3;

        System.out.println(route(1) + " " + route(small) + " " + route(letter) + " " + route(4L));
        System.out.println(route(boxed) + " " + route(2.5F) + " " + route("x") + " " + route());
        System.out.println(pick(5) + " " + pick(boxed) + " " + pick(5, 6));
    }

    static String route(int quantity) {
        return "int";
    }

    static String route(long quantity) {
        return "long";
    }

    static String route(double quantity) {
        return "double";
    }

    static String route(Integer quantity) {
        return "Integer";
    }

    static String route(Object quantity) {
        return "Object";
    }

    static String route(int... quantities) {
        return "varargs";
    }

    static String pick(long quantity) {
        return "long";
    }

    static String pick(Integer quantity) {
        return "Integer";
    }

    static String pick(int... quantities) {
        return "varargs";
    }
}
