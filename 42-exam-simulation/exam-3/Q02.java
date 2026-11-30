// objective: Using Object-Oriented Concepts in Java
// key: B, C
// expect: does not compile
// message: an enclosing instance that contains Outer.Inner is required
// message: qualified new of static class
// message: cannot find symbol
public class Q02 {
    static class Outer {
        class Inner {
        }

        static class Nested {
        }
    }

    static class Client {
        void run() {
            Outer outer = new Outer();
            Outer.Inner a = new Outer.Inner();
            Outer.Inner b = new Outer().new Inner();
            Outer.Nested c = new Outer.Nested();
            Outer.Nested d = outer.new Nested();
            Inner e = outer.new Inner();
        }
    }

    public static void main(String[] args) {
        new Client().run();
    }
}
