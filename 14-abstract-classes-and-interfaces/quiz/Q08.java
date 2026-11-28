// expect: output
// > BA YA
public class Q08 {
    interface A {
        default String who() {
            return "A";
        }
    }

    interface B extends A {
        default String who() {
            return "B" + A.super.who();
        }
    }

    interface C extends A {
    }

    static class X implements B, C {
    }

    static class Y implements C {
        public String who() {
            return "Y" + C.super.who();
        }
    }

    public static void main(String[] args) {
        System.out.println(new X().who() + " " + new Y().who());
    }
}
