// expect: output
// > true
public class Trap01Fixed {
    public static void main(String[] args) {
        String prefix = "KB-";
        String sku = prefix + 21;
        System.out.println(sku.equals("KB-21"));
    }
}
