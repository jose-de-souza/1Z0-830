// expect: output
// > 0
public class Trap02Fixed {
    public static void main(String[] args) {
        int stock = 0;
        int orders = 0;
        if (stock > 0) {
            orders++;
            orders += 10;
        }
        System.out.println(orders);
    }
}
