/** Demonstrates runtime method dispatch through a superclass reference. */
public class InheritanceExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
    * was sent to another method.
     */
    public static void main(String[] args) {
        // Declared type is Animal; runtime type selects Dog.speak().
        Animal animal = new Dog("Mika");
        System.out.println(animal.speak());
    }

    /** Capability shared by types that expose a name. */
    interface Named { String name(); }
    abstract static class Animal implements Named {
        private final String name;
        Animal(String name) { this.name = name; }
        public String name() { return name; }
        abstract String speak();
    }
    static final class Dog extends Animal {
        Dog(String name) { super(name); }
        @Override String speak() { return name() + " says woof"; }
    }
}