/** Shows what a try-with-resources statement does with one resource and with two. */
public class ResourceBasics {
    static class Channel implements AutoCloseable {
        private final String name;

        Channel(String name) {
            this.name = name;
            System.out.println("open " + name);
        }

        void send(String text) {
            System.out.println(name + " sends " + text);
        }

        @Override
        public void close() {
            System.out.println("close " + name);
        }
    }

    public static void main(String[] args) {
        try (Channel orders = new Channel("orders")) {
            orders.send("O-1");
        }
        System.out.println("after the first statement");

        try (Channel stock = new Channel("stock"); Channel audit = new Channel("audit")) {
            stock.send("S-1");
            audit.send("A-1");
        }
        System.out.println("after the second statement");

        try (Channel mail = new Channel("mail")) {
            mail.send("M-1");
            throw new IllegalStateException("mail server is down");
        } catch (IllegalStateException problem) {
            System.out.println("catch: " + problem.getMessage());
        } finally {
            System.out.println("finally");
        }
    }
}
