// expect: output
// > 2000
public class Trap01Fixed {
    public static void main(String[] args) {
        long cents = Math.round(1999.5);
        System.out.println(cents);
    }
}
