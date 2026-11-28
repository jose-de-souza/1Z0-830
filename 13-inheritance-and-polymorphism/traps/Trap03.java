// expect: does not compile
// message: return type long is not compatible with int
public class Trap03 {
    static class Method {
        int feeCents() {
            return 0;
        }
    }

    static class Delivery extends Method {
        @Override
        long feeCents() {
            return 799;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Delivery().feeCents());
    }
}
