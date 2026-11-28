/** Shows how + decides between addition and concatenation. */
public class Concatenation {
    public static void main(String[] args) {
        String missing = null;

        System.out.println(1 + 2 + "3");
        System.out.println("1" + 2 + 3);
        System.out.println("1" + (2 + 3));
        System.out.println('a' + 'b' + "c");
        System.out.println("c" + 'a' + 'b');
        System.out.println("value: " + missing + " " + true + " " + 1.0);

        String sku = "KB";
        sku += 21;
        sku += '-' + 1;
        System.out.println(sku);
    }
}
