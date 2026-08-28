/** Base type whose component annotation is inherited by subclasses. */
@StoreComponent("checkout")
public abstract class BaseCheckoutProcessor {
    public abstract CheckoutResult process(CheckoutRequest request);
}