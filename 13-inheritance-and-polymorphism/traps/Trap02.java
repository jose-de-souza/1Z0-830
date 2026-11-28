// expect: does not compile
// message: attempting to assign weaker access privileges; was public
public class Trap02 {
    static class Method {
        public String route() {
            return "warehouse";
        }
    }

    static class Delivery extends Method {
        @Override
        String route() {
            return "doorstep";
        }
    }

    public static void main(String[] args) {
        System.out.println(new Delivery().route());
    }
}
