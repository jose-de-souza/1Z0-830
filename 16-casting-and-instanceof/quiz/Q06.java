// expect: output
// > base sub Sub pick(Base) pick(Sub) pick(Base)
public class Q06 {
    static class Base {
        String id = "base";

        String who() {
            return "Base";
        }
    }

    static class Sub extends Base {
        String id = "sub";

        @Override
        String who() {
            return "Sub";
        }
    }

    static String pick(Base value) {
        return "pick(Base)";
    }

    static String pick(Sub value) {
        return "pick(Sub)";
    }

    public static void main(String[] args) {
        Sub sub = new Sub();
        Base base = sub;
        System.out.println(((Base) sub).id + " " + ((Sub) base).id + " " + ((Base) sub).who()
                + " " + pick(base) + " " + pick((Sub) base) + " " + pick((Base) sub));
    }
}
