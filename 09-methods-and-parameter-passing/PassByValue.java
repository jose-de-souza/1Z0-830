/** Shows that a method receives copies: of a number, or of a reference. */
public class PassByValue {
    public static void main(String[] args) {
        int stock = 5;
        String label = "KB";
        StringBuilder note = new StringBuilder("KB");
        int[] prices = {100, 250};

        change(stock, label, note, prices);
        System.out.println(stock + " " + label + " " + note + " " + prices[0]);

        replace(note, prices);
        System.out.println(note + " " + prices[0]);

        stock = doubled(stock);
        System.out.println(stock);
    }

    static void change(int stock, String label, StringBuilder note, int[] prices) {
        stock = 99;
        label = label + "-21";
        note.append("-21");
        prices[0] = 0;
    }

    static void replace(StringBuilder note, int[] prices) {
        note = new StringBuilder("replaced");
        prices = new int[] {7, 7};
        note.append("!");
        prices[0] = 8;
    }

    static int doubled(int stock) {
        return stock * 2;
    }
}
