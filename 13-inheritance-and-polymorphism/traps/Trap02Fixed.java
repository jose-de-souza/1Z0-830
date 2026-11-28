// expect: output
// > doorstep
public class Trap02Fixed {
    static class Method {
        public String route() {
            return "warehouse";
        }
    }

    static class Delivery extends Method {
        @Override
        public String route() {
            return "doorstep";
        }
    }

    public static void main(String[] args) {
        System.out.println(new Delivery().route());
    }
}
