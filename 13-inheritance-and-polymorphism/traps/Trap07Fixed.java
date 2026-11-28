// expect: output
// > delivery x
public class Trap07Fixed {
    static class Method {
        String describe(Object detail) {
            return "method " + detail;
        }
    }

    static class Delivery extends Method {
        @Override
        String describe(Object detail) {
            return "delivery " + detail;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Delivery().describe("x"));
    }
}
