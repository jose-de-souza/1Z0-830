// expect: does not compile
// message: incompatible types: int cannot be converted to boolean
public class Trap01 {
    public static void main(String[] args) {
        int stock = 5;
        if (stock = 5) {
            System.out.println("five left");
        }
    }
}
