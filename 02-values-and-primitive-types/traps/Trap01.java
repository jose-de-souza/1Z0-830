// expect: does not compile
// message: incompatible types: possible lossy conversion from int to byte
public class Trap01 {
    public static void main(String[] args) {
        byte stock = 10;
        byte incoming = 20;
        byte total = stock + incoming;
        System.out.println(total);
    }
}
