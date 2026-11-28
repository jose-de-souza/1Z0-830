/** Shows that a record protects its references, not the objects behind them. */
public class RecordShallow {
    record Cart(String id, int[] quantities) {
    }

    record SafeCart(String id, int[] quantities) {
        SafeCart {
            quantities = quantities.clone();
        }
    }

    public static void main(String[] args) {
        int[] quantities = {1, 2};
        Cart cart = new Cart("C-1", quantities);
        SafeCart safeCart = new SafeCart("C-1", quantities);

        quantities[0] = 99;
        System.out.println("cart sees " + cart.quantities()[0] + ", safe cart sees " + safeCart.quantities()[0]);

        Cart first = new Cart("C-2", new int[] {1});
        Cart second = new Cart("C-2", new int[] {1});
        System.out.println("equal carts with equal arrays: " + first.equals(second));
    }
}
