// expect: does not compile
// message: cannot find symbol
// message: variable status
public class Trap01 {
    public static void main(String[] args) {
        int stock = 3;
        if (stock > 0) {
            String status = "available";
        }
        System.out.println(status);
    }
}
