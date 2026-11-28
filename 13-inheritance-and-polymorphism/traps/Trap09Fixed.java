// expect: output
// > TRK-1
public class Trap09Fixed {
    static class Method {
        String route() {
            return "warehouse";
        }
    }

    static class Delivery extends Method {
        String tracking() {
            return "TRK-1";
        }
    }

    public static void main(String[] args) {
        Delivery delivery = new Delivery();
        System.out.println(delivery.tracking());
    }
}
