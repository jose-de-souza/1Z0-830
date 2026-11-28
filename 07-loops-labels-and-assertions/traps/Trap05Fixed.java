// expect: output
// > nothing to ship
public class Trap05Fixed {
    public static void main(String[] args) {
        int stock = 0;
        while (stock > 0) {
            stock--;
            System.out.println("shipped one, stock is " + stock);
        }
        System.out.println("nothing to ship");
    }
}
