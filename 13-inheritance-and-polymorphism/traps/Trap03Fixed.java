// expect: output
// > 799
public class Trap03Fixed {
    static class Method {
        long feeCents() {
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
