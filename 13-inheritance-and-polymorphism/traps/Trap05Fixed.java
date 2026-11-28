// expect: output
// > carrier
public class Trap05Fixed {
    static class Method {
        String channel() {
            return "general";
        }
    }

    static class Delivery extends Method {
        @Override
        String channel() {
            return "carrier";
        }
    }

    public static void main(String[] args) {
        Method method = new Delivery();
        System.out.println(method.channel());
    }
}
