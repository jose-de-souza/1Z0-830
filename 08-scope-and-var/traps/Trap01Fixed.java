// expect: output
// > available
public class Trap01Fixed {
    public static void main(String[] args) {
        int stock = 3;
        String status = "sold out";
        if (stock > 0) {
            status = "available";
        }
        System.out.println(status);
    }
}
