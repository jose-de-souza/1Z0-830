/** Shows which branch a conditional expression evaluates and which type it has. */
public class TernaryTypes {
    public static void main(String[] args) {
        int stock = 3;
        String status = stock > 0 ? "in stock" : "sold out";
        System.out.println(status);

        System.out.println(stock > 5 ? 1 : 2.0);
        System.out.println(true ? 1 : 2.0);
        System.out.println(true ? 'a' : 0);
        System.out.println(true ? 'a' : stock);

        int calls = 0;
        int chosen = stock > 0 ? ++calls : calls + 100;
        System.out.println(chosen + " " + calls);

        String size = stock > 10 ? "large" : stock > 2 ? "medium" : "small";
        System.out.println(size);
    }
}
