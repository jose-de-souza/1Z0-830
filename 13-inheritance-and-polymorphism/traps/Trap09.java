// expect: does not compile
// message: cannot find symbol
// message: method tracking()
public class Trap09 {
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
        Method method = new Delivery();
        System.out.println(method.tracking());
    }
}
