/** Shows an object that cannot change after it is created, next to one that only looks that way. */
public class ImmutableOrder {
    static final class LeakyOrder {
        private final int[] quantities;

        LeakyOrder(int[] quantities) {
            this.quantities = quantities;
        }

        int[] quantities() {
            return quantities;
        }
    }

    static final class SafeOrder {
        private final String sku;
        private final int[] quantities;

        SafeOrder(String sku, int[] quantities) {
            this.sku = sku;
            this.quantities = quantities.clone();
        }

        String sku() {
            return sku;
        }

        int[] quantities() {
            return quantities.clone();
        }

        SafeOrder withSku(String newSku) {
            return new SafeOrder(newSku, quantities);
        }
    }

    public static void main(String[] args) {
        int[] source = {1, 2};
        LeakyOrder leaky = new LeakyOrder(source);
        SafeOrder safe = new SafeOrder("KB-21", source);

        source[0] = 99;
        leaky.quantities()[1] = 77;
        safe.quantities()[1] = 55;

        System.out.println("leaky: " + leaky.quantities()[0] + " " + leaky.quantities()[1]);
        System.out.println("safe: " + safe.quantities()[0] + " " + safe.quantities()[1]);

        SafeOrder renamed = safe.withSku("KB-22");
        System.out.println(safe.sku() + " " + renamed.sku() + " " + (safe == renamed));
    }
}
