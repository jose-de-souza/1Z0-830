// expect: throws java.lang.AssertionError
// > 3
// > low 2
// options: -ea
public class Q08 {
    public static void main(String[] args) {
        int stock = 3;
        assert stock > 0 : stock--;
        System.out.println(stock);
        assert --stock > 5 : "low " + stock;
        System.out.println(stock);
        System.out.println("done");
    }
}
