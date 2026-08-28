import java.util.Map;

/** Provides a type-inferred lookup for arbitrary key and value types. */
public final class MapLookup {
    private MapLookup() {
    }

    public static <K, V> V read(Map<K, V> map, K key) {
        return map.get(key);
    }
}