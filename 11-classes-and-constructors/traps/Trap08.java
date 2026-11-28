// expect: does not compile
// message: Registry() has private access in Registry
public class Trap08 {
    public static void main(String[] args) {
        Registry registry = new Registry();
        System.out.println(registry.name);
    }
}

class Registry {
    String name = "main registry";

    private Registry() {
    }
}
