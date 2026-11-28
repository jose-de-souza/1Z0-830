// expect: output
// > shipped one, stock is -1
public class Trap05 {
    public static void main(String[] args) {
        int stock = 0;
        do {
            stock--;
            System.out.println("shipped one, stock is " + stock);
        } while (stock > 0);
    }
}
