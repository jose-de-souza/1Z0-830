// objective: Using Object-Oriented Concepts in Java
// key: A, C, E
// expect: does not compile
// message: modifier protected not allowed here
// message: illegal combination of modifiers: static and default
// message: 2 errors
public class Q43 {
    interface A { private void x() {} }
    interface B { protected void x(); }
    interface C { static void x() {} }
    interface D { default static void x() {} }
    interface E { private static void x() {} }

    public static void main(String[] args) {
        C.x();
    }
}
