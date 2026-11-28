// expect: output
// > 3
public class Trap03 {
    static int created = 3;

    public static void main(String[] args) {
        Trap03 none = null;
        System.out.println(none.created);
    }
}
