// expect: does not compile
// message: non-static variable units cannot be referenced from a static context
public class Trap01 {
    int units = 5;

    static int doubled() {
        return units * 2;
    }

    public static void main(String[] args) {
        System.out.println(doubled());
    }
}
