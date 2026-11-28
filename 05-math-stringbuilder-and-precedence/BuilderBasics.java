/** Shows that a StringBuilder changes in place and returns itself. */
public class BuilderBasics {
    public static void main(String[] args) {
        StringBuilder receipt = new StringBuilder("Order");
        StringBuilder same = receipt.append(' ').append("O-901").append(':').append(2).append(true);
        System.out.println(receipt + " " + (same == receipt) + " " + receipt.length());

        receipt.insert(0, "# ");
        System.out.println(receipt);
        receipt.replace(2, 7, "Cart");
        System.out.println(receipt);
        receipt.delete(receipt.indexOf(":"), receipt.length());
        System.out.println(receipt);
        receipt.deleteCharAt(0).setCharAt(0, '>');
        System.out.println(receipt);

        String part = receipt.substring(1, 5);
        System.out.println(part + " " + receipt + " " + receipt.charAt(1));
        receipt.setLength(5);
        System.out.println(receipt.reverse() + " " + receipt.isEmpty());
    }
}
