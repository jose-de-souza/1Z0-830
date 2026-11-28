// expect: output
// > [kb-21!][ KB21 ]6
public class Q01 {
    public static void main(String[] args) {
        String sku = " kb-21 ";
        sku.strip();
        String code = sku.toUpperCase().replace("-", "");
        sku = sku.strip().concat("!");
        System.out.println("[" + sku + "][" + code + "]" + code.length());
    }
}
