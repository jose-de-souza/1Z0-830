// expect: does not compile
// message: incompatible types: String cannot be converted to StringBuilder
public class Trap05 {
    public static void main(String[] args) {
        StringBuilder sku = "KB-21";
        System.out.println(sku);
    }
}
