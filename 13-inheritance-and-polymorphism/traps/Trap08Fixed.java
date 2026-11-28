// expect: output
// > created: delivery to EU
public class Trap08Fixed {
    static class Method {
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
        Method delivery = new Delivery("EU");
        System.out.println("created: " + delivery.label());
    }
}
