// expect: output
// > orders sends O-1
// > backup sends O-2
// > close backup
// > close orders
public class Trap02Fixed {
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
        try (Channel channel = new Channel("orders"); Channel backup = new Channel("backup")) {
            channel.send("O-1");
            backup.send("O-2");
        }
    }
}
