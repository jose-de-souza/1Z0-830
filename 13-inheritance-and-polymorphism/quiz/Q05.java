// expect: output
// > CAB AB AB
public class Q05 {
    static class A {
        String route() {
            return "A";
        }
    }

    static class B extends A {
        @Override
        String route() {
            return super.route() + "B";
        }
    }

    static class C extends B {
        @Override
        String route() {
            return "C" + super.route();
        }
    }

    public static void main(String[] args) {
        A x = new C();
        B y = new B();
        A z = y;
        System.out.println(x.route() + " " + y.route() + " " + z.route());
    }
}
