// expect: output
// > 20
public class Trap06Fixed {
    interface Limits {
        int MAX = 10;
    }

    public static void main(String[] args) {
        int raised = Limits.MAX * 2;
        System.out.println(raised);
    }
}
