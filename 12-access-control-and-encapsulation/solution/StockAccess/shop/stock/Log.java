package shop.stock;

/** Visible inside the package only. */
final class Log {
    private Log() {
    }

    static void line(String text) {
        System.out.println("log: " + text);
    }
}
