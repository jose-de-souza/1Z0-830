/** Shows that a cast changes what the compiler chooses, never what the object is. */
public class CastEffects {
    static class Base {
        String id = "base field";

        String who() {
            return "Base.who";
        }
    }

    static class Sub extends Base {
        String id = "sub field";

        @Override
        String who() {
            return "Sub.who";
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

        System.out.println(sub.id + " / " + ((Base) sub).id + " / " + ((Sub) base).id);
        System.out.println(pick(sub) + " / " + pick((Base) sub) + " / " + pick((Sub) base));
        System.out.println(sub.who() + " / " + ((Base) sub).who());
    }
}
