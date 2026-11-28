/** Shows that the object, not the variable, decides which overriding method runs. */
public class Overriding {
    static class Method {
        String route() {
            return "warehouse";
        }

        long feeCents() {
            return 0;
        }

        String summary() {
            return route() + ", fee " + feeCents();
        }

        Method copy() {
            return new Method();
        }
    }

    static class Delivery extends Method {
        @Override
        String route() {
            return super.route() + " -> doorstep";
        }

        @Override
        long feeCents() {
            return 799;
        }

        @Override
        Delivery copy() {
            return new Delivery();
        }
    }

    public static void main(String[] args) {
        Method plain = new Method();
        Method delivery = new Delivery();

        System.out.println(plain.summary());
        System.out.println(delivery.summary());
        System.out.println(delivery.copy().route());
    }
}
