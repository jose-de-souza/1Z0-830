/** Shows what a subclass inherits and in which order an object of it is built. */
public class InheritanceBasics {
    static class Shipment {
        private final String orderId;
        protected int parcels = 1;

        Shipment(String orderId) {
            this.orderId = orderId;
            System.out.println("Shipment constructor");
        }

        String orderId() {
            return orderId;
        }

        String describe() {
            return orderId + " with " + parcels + " parcels";
        }
    }

    static class ExpressShipment extends Shipment {
        private final int hours;

        ExpressShipment(String orderId, int hours) {
            super(orderId);
            this.hours = hours;
            parcels = 2;
            System.out.println("ExpressShipment constructor");
        }

        int hours() {
            return hours;
        }
    }

    public static void main(String[] args) {
        ExpressShipment express = new ExpressShipment("ORD-1", 24);
        System.out.println(express.orderId() + " " + express.hours());
        System.out.println(express.describe());

        Shipment asShipment = express;
        Object asObject = express;
        System.out.println((asShipment == express) + " " + (asObject == express));
    }
}
