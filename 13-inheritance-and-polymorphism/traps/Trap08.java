// expect: output
// > created: delivery to null
public class Trap08 {
    static class Method {
        Method() {
            System.out.println("created: " + label());
        }

        String label() {
            return "method";
        }
    }

    static class Delivery extends Method {
        private final String zone;

        Delivery(String zone) {
            this.zone = zone;
        }

        @Override
        String label() {
            return "delivery to " + zone;
        }
    }

    public static void main(String[] args) {
        new Delivery("EU");
    }
}
