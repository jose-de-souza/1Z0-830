// expect: output
// > waiting
public class Trap02Fixed {
    public static void main(String[] args) {
        boolean shipped = false;
        if (shipped) {
            System.out.println("shipped");
        } else {
            System.out.println("waiting");
        }
    }
}
