// expect: output
// > 30
public class Trap01Fixed {
    public static void main(String[] args) {
        byte stock = 10;
        byte incoming = 20;
        int total = stock + incoming;
        System.out.println(total);
    }
}
