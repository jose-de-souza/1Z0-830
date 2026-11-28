// expect: output
// > 0
public class Trap07Fixed {
    public static void main(String[] args) {
        Integer threshold = null;
        int limit = threshold == null ? 0 : threshold;
        System.out.println(limit);
    }
}
