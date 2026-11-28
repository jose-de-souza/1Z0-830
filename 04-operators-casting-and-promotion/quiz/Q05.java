// expect: does not compile
// message: boolean a = 1 < quantity < 10;
// message: boolean c = ok == 1;
// message: boolean d = !quantity;
// message: 3 errors
public class Q05 {
    public static void main(String[] args) {
        int quantity = 5;
        boolean ok = true;
        boolean a = 1 < quantity < 10;
        boolean b = quantity == 5.0;
        boolean c = ok == 1;
        boolean d = !quantity;
        int e = ok ? 1 : 0;
        boolean f = ok & quantity > 3;
        System.out.println("" + a + b + c + d + e + f);
    }
}
