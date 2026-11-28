// expect: output
// > order received
public class Trap02Fixed {
    static String greeting() {
        return "order received";
    }

    public static void main(String[] args) {
        System.out.println(greeting());
    }
}
