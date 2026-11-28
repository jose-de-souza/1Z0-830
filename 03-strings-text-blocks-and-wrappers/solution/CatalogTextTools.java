// expect: output
// > Mechanical Keyboard (KB)
// >   page: /products/mechanical-keyboard
// >   reorder below 12
// > Wireless Mouse (MS10)
// >   page: /products/wireless-mouse
// >   no threshold
// > 2 fields without a limit, 3 with -1
/** Model solution of the practice lab. */
public class CatalogTextTools {
    static String urlSegment(String name) {
        return name.strip().toLowerCase().replace(' ', '-');
    }

    static String skuPrefix(String sku) {
        int dash = sku.indexOf('-');
        return dash < 0 ? sku : sku.substring(0, dash);
    }

    static Integer threshold(String text) {
        String clean = text.strip();
        return clean.isEmpty() ? null : Integer.valueOf(clean);
    }

    static String describe(String row) {
        String[] fields = row.split(",", -1);
        Integer threshold = threshold(fields[2]);
        String reorder = threshold == null ? "no threshold" : "reorder below " + threshold;
        return """
                %s (%s)
                  page: /products/%s
                  %s""".formatted(fields[1].strip(), skuPrefix(fields[0]), urlSegment(fields[1]), reorder);
    }

    public static void main(String[] args) {
        System.out.println(describe("KB-21, Mechanical Keyboard ,12"));
        System.out.println(describe("MS10,Wireless Mouse,"));
        System.out.println("MS10,Wireless Mouse,".split(",").length + " fields without a limit, "
                + "MS10,Wireless Mouse,".split(",", -1).length + " with -1");
    }
}
