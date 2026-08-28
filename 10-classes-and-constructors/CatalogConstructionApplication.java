/** Runs the catalog construction example. */
public final class CatalogConstructionApplication {
    private CatalogConstructionApplication() {
    }

    public static void main(String[] args) {
        var keyboard = new CatalogProduct("KB-21", "Mechanical Keyboard", 12_999, 4);
        var mouse = new CatalogProduct("MS-10", "Wireless Mouse", 4_999);
        var featuredProduct = keyboard;
        var session = new CatalogSession();

        mouse.receiveStock(8);
        session.select("KB-21");

        System.out.println(keyboard.description());
        System.out.println(mouse.description());
        System.out.println("Featured aliases keyboard: " + (featuredProduct == keyboard));
        System.out.println("Keyboard is mouse: " + (keyboard == mouse));
        System.out.println(session.summary());
    }
}