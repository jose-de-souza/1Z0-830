// expect: output
// > KB-21-BLACK
public class Trap04 {
    public static void main(String[] args) {
        StringBuilder sku = new StringBuilder("KB-21-BLACK");
        sku.substring(0, 5);
        System.out.println(sku);
    }
}
