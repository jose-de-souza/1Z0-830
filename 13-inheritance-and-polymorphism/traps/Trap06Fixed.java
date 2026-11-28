// expect: output
// > delivery
public class Trap06Fixed {
    static class Method {
        String label() {
            return "method";
        }
    }

    static class Delivery extends Method {
        @Override
        String label() {
            return "delivery";
        }
    }

    public static void main(String[] args) {
        Method method = new Delivery();
        System.out.println(method.label());
    }
}
