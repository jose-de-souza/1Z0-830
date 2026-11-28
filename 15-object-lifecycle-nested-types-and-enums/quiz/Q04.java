// expect: does not compile
// message: Inner b = new Inner();
// message: qualified new of static class
// message: 2 errors
public class Q04 {
    class Inner {
    }

    static class Nested {
    }

    void instance() {
        Inner fromInstance = new Inner();
    }

    public static void main(String[] args) {
        Nested a = new Nested();
        Inner b = new Inner();
        Q04 outer = new Q04();
        Inner c = outer.new Inner();
        Q04.Nested d = new Q04.Nested();
        Inner e = new Q04().new Inner();
        Nested f = outer.new Nested();
        System.out.println("" + a + b + c + d + e + f);
    }
}
