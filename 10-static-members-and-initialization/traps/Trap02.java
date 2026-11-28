// expect: does not compile
// message: non-static method greeting() cannot be referenced from a static context
public class Trap02 {
    String greeting() {
        return "order received";
    }

    public static void main(String[] args) {
        System.out.println(greeting());
    }
}
