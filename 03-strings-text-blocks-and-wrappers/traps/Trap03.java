// expect: throws java.lang.StringIndexOutOfBoundsException
public class Trap03 {
    public static void main(String[] args) {
        String sku = "KB21";
        String prefix = sku.substring(0, sku.indexOf("-"));
        System.out.println(prefix);
    }
}
