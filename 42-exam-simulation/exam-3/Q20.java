// objective: Using Object-Oriented Concepts in Java
// key: C
// expect: output
// > BA EBA sA
public class Q20 {
    interface A {
        default String who() {
            return "A";
        }

        static String make() {
            return "sA";
        }
    }

    interface B extends A {
        @Override
        default String who() {
            return "B" + A.super.who();
        }
    }

    interface C extends A {
    }

    static class D implements B, C {
    }

    static class E implements B, C {
        @Override
        public String who() {
            return "E" + B.super.who();
        }
    }

    public static void main(String[] args) {
        System.out.println(new D().who() + " " + new E().who() + " " + A.make());
    }
}
