/** Shows a resource that was created before the try statement. */
public class ExistingVariable {
    static class Channel implements AutoCloseable {
        private final String name;
        private boolean open = true;

        Channel(String name) {
            this.name = name;
        }

        void send(String text) {
            if (!open) {
                throw new IllegalStateException(name + " is closed");
            }
            System.out.println(name + " sends " + text);
        }

        @Override
        public void close() {
            open = false;
            System.out.println("close " + name);
        }
    }

    public static void main(String[] args) {
        Channel orders = new Channel("orders");
        final Channel audit = new Channel("audit");
        try (orders; audit; Channel mail = new Channel("mail")) {
            orders.send("O-1");
            audit.send("A-1");
            mail.send("M-1");
        }

        try {
            orders.send("O-2");
        } catch (IllegalStateException problem) {
            System.out.println("after the statement: " + problem.getMessage());
        }
    }
}
