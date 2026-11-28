// expect: output
// > 10.5
public class Trap06Fixed {
    public static void main(String[] args) {
        var total = 10.0;
        total = 10.5;
        System.out.println(total);
    }
}
