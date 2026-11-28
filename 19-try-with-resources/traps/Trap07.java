// expect: throws java.lang.IllegalStateException
// > orders sends hello
// > close orders
public class Trap07 {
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

    static Channel connect() {
        try (Channel channel = new Channel("orders")) {
            channel.send("hello");
            return channel;
        }
    }

    public static void main(String[] args) {
        Channel channel = connect();
        channel.send("O-1");
    }
}
