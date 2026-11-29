// objective: Using Object-Oriented Concepts in Java
// key: A, C
// expect: does not compile
// message: sealed, non-sealed or final modifiers expected
// message: class is not allowed to extend sealed class
// message: 3 errors
public class Q21 {
    sealed interface Shape permits Circle, Square, Blob {}

    record Circle(int radius) implements Shape {}

    static class Square implements Shape {}

    static non-sealed class Blob implements Shape {}

    static final class Dot implements Shape {}

    enum Triangle implements Shape { ONLY }

    public static void main(String[] args) {
        System.out.println(new Circle(1));
    }
}
