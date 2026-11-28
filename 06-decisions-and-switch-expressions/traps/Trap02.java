// expect: output
// > 10
public class Trap02 {
    public static void main(String[] args) {
        int stock = 0;
        int orders = 0;
        if (stock > 0)
            orders++;
            orders += 10;
        System.out.println(orders);
    }
}
