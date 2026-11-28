// expect: output
// > KB21
public class Trap03Fixed {
    public static void main(String[] args) {
        String sku = "KB21";
        int dash = sku.indexOf("-");
        String prefix = dash < 0 ? sku : sku.substring(0, dash);
        System.out.println(prefix);
    }
}
