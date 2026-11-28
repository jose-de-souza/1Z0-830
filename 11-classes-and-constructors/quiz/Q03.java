// expect: does not compile
// message: Object a2 = new A(5);
// message: Object b1 = new B();
// message: 2 errors
public class Q03 {
    static class A {
    }

    static class B {
        B(int x) {
        }
    }

    static class C {
        void C() {
        }
    }

    static class D {
        D() {
        }

        D(String s) {
            this();
        }
    }

    public static void main(String[] args) {
        Object a1 = new A();
        Object a2 = new A(5);
        Object b1 = new B();
        Object b2 = new B(1);
        Object c1 = new C();
        Object d1 = new D("x");
        System.out.println("" + a1 + a2 + b1 + b2 + c1 + d1);
    }
}
