// expect: does not compile
// message: variable channel used as a try-with-resources resource neither final nor effectively final
public class Trap03 {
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
        Channel channel = new Channel("orders");
        channel = new Channel("backup");
        try (channel) {
            channel.send("O-1");
        }
    }
}
