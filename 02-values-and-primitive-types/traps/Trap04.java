// expect: output
// > 5
public class Trap04 {
    public static void main(String[] args) {
        int stock = 5;
        stock = stock++;
        System.out.println(stock);
    }
}
