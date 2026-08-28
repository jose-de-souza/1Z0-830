import java.util.ArrayList;
import java.util.List;

/** Manages the ordered SKU lines in a mutable shopping cart. */
public final class ShoppingCartService {
    private final List<String> skus;

    public ShoppingCartService(List<String> initialSkus) {
        skus = new ArrayList<>(initialSkus);
    }

    public void insert(int index, String sku) {
        skus.add(index, sku);
    }

    public String replace(int index, String sku) {
        return skus.set(index, sku);
    }

    public boolean removeSku(String sku) {
        return skus.remove(sku);
    }

    public String removeLine(int index) {
        return skus.remove(index);
    }

    public int removeDiscontinued(List<String> discontinuedSkus) {
        int originalSize = skus.size();
        skus.removeIf(discontinuedSkus::contains);
        return originalSize - skus.size();
    }

    public List<String> view() {
        return List.copyOf(skus);
    }
}