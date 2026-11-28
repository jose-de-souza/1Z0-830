// expect: output
// > done
public class Trap01Fixed {
    public static void main(String[] args) {
        int stock = 0;
        if (stock > 0) {
            System.out.println("shipping the order");
        }
        System.out.println("done");
    }
}
