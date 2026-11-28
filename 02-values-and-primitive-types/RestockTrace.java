/** One restock calculation, traced line by line in the lesson. */
public class RestockTrace {
    @SuppressWarnings("lossy-conversions")
    public static void main(String[] args) {
        int stock = 8;
        int sold = 3;
        long priceInCents = 12_999L;
        byte shelf = 120;

        stock -= sold++;
        int pairs = stock / 2;
        int single = stock % 2;
        long value = priceInCents * stock;
        shelf += stock + sold;
        boolean reorder = stock < 6 && ++sold > 4;

        System.out.println("stock " + stock + ", sold " + sold);
        System.out.println("pairs " + pairs + ", single " + single);
        System.out.println("value " + value + ", shelf " + shelf);
        System.out.println("reorder " + reorder);
    }
}
