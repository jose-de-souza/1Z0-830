// expect: output
// > Hello Bot. HELLO LOUD!
public class Q07 {
    interface Greeter {
        String name();

        default String greet() {
            return "Hello " + name() + suffix();
        }

        private String suffix() {
            return name().length() > 3 ? "!" : ".";
        }
    }

    static class Bot implements Greeter {
        public String name() {
            return "Bot";
        }
    }

    static class Loud implements Greeter {
        public String name() {
            return "Loud";
        }

        public String greet() {
            return Greeter.super.greet().toUpperCase();
        }
    }

    public static void main(String[] args) {
        Greeter[] greeters = {new Bot(), new Loud()};
        for (Greeter greeter : greeters) {
            System.out.print(greeter.greet() + " ");
        }
        System.out.println();
    }
}
