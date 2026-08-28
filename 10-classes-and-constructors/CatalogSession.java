/** Holds optional state using the compiler-provided no-argument constructor. */
public final class CatalogSession {
    String selectedSku;
    int viewedProducts;

    public void select(String sku) {
        selectedSku = sku;
        viewedProducts++;
    }

    public String summary() {
        return "Session: selected=" + selectedSku + ", viewed=" + viewedProducts;
    }
}