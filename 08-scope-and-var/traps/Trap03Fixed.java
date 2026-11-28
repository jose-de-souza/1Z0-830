// expect: output
// > LOW
public class Trap03Fixed {
    public static void main(String[] args) {
        int stock = 3;
        String status;
        if (stock <= 0) {
            status = "OUT";
        } else if (stock < 10) {
            status = "LOW";
        } else {
            status = "OK";
        }
        System.out.println(status);
    }
}
