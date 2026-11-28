// expect: output
// > false
public class Trap01 {
    public static void main(String[] args) {
        String prefix = "KB-";
        String sku = prefix + 21;
        System.out.println(sku == "KB-21");
    }
}
