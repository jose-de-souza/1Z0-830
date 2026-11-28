// expect: output
// > orders sends O-1
// > catch
// > close orders
// > finally
public class Trap06Fixed {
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
        try (Channel channel = new Channel("orders")) {
            try {
                channel.send("O-1");
                throw new IllegalStateException("failed");
            } catch (IllegalStateException problem) {
                System.out.println("catch");
            }
        } finally {
            System.out.println("finally");
        }
    }
}
