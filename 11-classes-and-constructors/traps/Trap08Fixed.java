// expect: output
// > main registry
public class Trap08Fixed {
    public static void main(String[] args) {
        Registry registry = Registry.create();
        System.out.println(registry.name);
    }
}

class Registry {
    String name = "main registry";

    private Registry() {
    }

    static Registry create() {
        return new Registry();
    }
}
