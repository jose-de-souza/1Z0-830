// expect: does not compile
// message: try-with-resources not applicable to variable type
public class Trap01 {
    public static void main(String[] args) {
        try (String text = "orders.csv") {
            System.out.println(text.length());
        }
    }
}
