// expect: output
// > general
public class Trap05 {
    static class Method {
        static String channel() {
            return "general";
        }
    }

    static class Delivery extends Method {
        static String channel() {
            return "carrier";
        }
    }

    public static void main(String[] args) {
        Method method = new Delivery();
        System.out.println(method.channel());
    }
}
