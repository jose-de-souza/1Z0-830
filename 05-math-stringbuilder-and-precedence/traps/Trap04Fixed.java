// expect: output
// > KB-21
public class Trap04Fixed {
    public static void main(String[] args) {
        StringBuilder sku = new StringBuilder("KB-21-BLACK");
        sku.setLength(5);
        System.out.println(sku);
    }
}
