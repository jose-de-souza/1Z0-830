// expect: output
// > 5
public class Trap01 {
    static void restock(int stock) {
        stock += 10;
    }

    public static void main(String[] args) {
        int stock = 5;
        restock(stock);
        System.out.println(stock);
    }
}
