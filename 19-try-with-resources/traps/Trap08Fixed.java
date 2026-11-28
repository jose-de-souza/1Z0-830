// expect: output
// > orders sends O-1
// > audit sends A-1
// > close audit
// > close orders
public class Trap08Fixed {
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
        try (Channel orders = new Channel("orders"); Channel audit = new Channel("audit");) {
            orders.send("O-1");
            audit.send("A-1");
        }
    }
}
