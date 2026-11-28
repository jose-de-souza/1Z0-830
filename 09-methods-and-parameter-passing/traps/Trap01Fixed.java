// expect: output
// > 15
public class Trap01Fixed {
    static int restock(int stock) {
        return stock + 10;
    }

    public static void main(String[] args) {
        int stock = 5;
        stock = restock(stock);
        System.out.println(stock);
    }
}
