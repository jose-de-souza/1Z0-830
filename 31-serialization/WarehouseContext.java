/** Nonserializable superclass whose constructor runs during deserialization. */
public class WarehouseContext {
    static int constructorCalls;

    private final String warehouse = "DEFAULT";

    public WarehouseContext() {
        constructorCalls++;
    }

    public String warehouse() {
        return warehouse;
    }
}