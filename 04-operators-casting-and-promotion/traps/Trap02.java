// expect: output
// > shipped
public class Trap02 {
    public static void main(String[] args) {
        boolean shipped = false;
        if (shipped = true) {
            System.out.println("shipped");
        } else {
            System.out.println("waiting");
        }
    }
}
