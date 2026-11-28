// expect: output
// > shipping the order
public class Trap01 {
    public static void main(String[] args) {
        int stock = 0;
        if (stock > 0); {
            System.out.println("shipping the order");
        }
    }
}
