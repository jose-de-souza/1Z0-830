/** Shows that a variable holds a reference, and that two variables can share one object. */
public class ObjectsAndReferences {
    static class Product {
        String name;
        int stock;
    }

    public static void main(String[] args) {
        Product keyboard = new Product();
        System.out.println(keyboard.name + " " + keyboard.stock);

        keyboard.name = "Keyboard";
        keyboard.stock = 4;

        Product featured = keyboard;
        featured.stock = 3;
        System.out.println(keyboard.stock + " " + (featured == keyboard));

        Product twin = new Product();
        twin.name = "Keyboard";
        twin.stock = 3;
        System.out.println(twin == keyboard);

        featured = null;
        System.out.println(keyboard.name + " " + (featured == null));
    }
}
