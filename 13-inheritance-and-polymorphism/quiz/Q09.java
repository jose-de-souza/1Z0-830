// expect: does not compile
// message: String b = m.tracking();
// message: Delivery d = m;
// message: String c = o.route();
// message: 3 errors
public class Q09 {
    static class Method {
        String route() {
            return "warehouse";
        }
    }

    static class Delivery extends Method {
        String tracking() {
            return "TRK";
        }
    }

    public static void main(String[] args) {
        Method m = new Delivery();
        Object o = m;
        String a = m.route();
        String b = m.tracking();
        Delivery d = m;
        String c = o.route();
        String e = o.toString();
        System.out.println(a + b + c + d + e);
    }
}
