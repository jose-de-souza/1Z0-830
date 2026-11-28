// expect: output
// > 12orf-erotS 11
public class Q05 {
    public static void main(String[] args) {
        StringBuilder sb = new StringBuilder("storefront");
        sb.insert(5, "-").replace(0, 1, "S").delete(sb.length() - 2, sb.length()).append(21).reverse();
        System.out.println(sb + " " + sb.length());
    }
}
