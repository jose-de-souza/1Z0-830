/** Shows what the compiler generates for a record. */
public class RecordBasics {
    public static void main(String[] args) {
        Money price = new Money(4_500, "usd");
        Money same = new Money(4_500, "USD");

        System.out.println(price);
        System.out.println(price.cents() + " " + price.currency());
        System.out.println(price.equals(same) + " " + (price == same));
        System.out.println(price.hashCode() == same.hashCode());
    }
}
