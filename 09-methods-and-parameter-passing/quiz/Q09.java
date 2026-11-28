// expect: output
// > 0 1 -1 2 1
public class Q09 {
    static int count(String... skus) {
        return skus == null ? -1 : skus.length;
    }

    public static void main(String[] args) {
        System.out.println(count() + " " + count((String) null) + " " + count((String[]) null)
                + " " + count("KB", "MS") + " " + count(new String[] {"KB"}));
    }
}
