// expect: output
// > Aa Ba a b
public class Q02 {
    static class A {
        String label = "a";

        String name() {
            return "A";
        }

        String show() {
            return name() + label;
        }
    }

    static class B extends A {
        String label = "b";

        @Override
        String name() {
            return "B";
        }
    }

    public static void main(String[] args) {
        A first = new A();
        A second = new B();
        B third = new B();
        System.out.println(first.show() + " " + second.show() + " " + second.label + " " + third.label);
    }
}
