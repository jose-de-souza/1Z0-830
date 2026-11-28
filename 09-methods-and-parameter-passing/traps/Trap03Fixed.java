// expect: output
// > 1
public class Trap03Fixed {
    static int level(int stock) {
        if (stock > 10) {
            return 2;
        } else if (stock > 0) {
            return 1;
        }
        return 0;
    }

    public static void main(String[] args) {
        System.out.println(level(5));
    }
}
