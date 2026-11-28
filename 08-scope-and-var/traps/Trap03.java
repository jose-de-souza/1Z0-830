// expect: does not compile
// message: variable status might not have been initialized
public class Trap03 {
    public static void main(String[] args) {
        int stock = 3;
        String status;
        if (stock <= 0) {
            status = "OUT";
        } else if (stock < 10) {
            status = "LOW";
        }
        System.out.println(status);
    }
}
