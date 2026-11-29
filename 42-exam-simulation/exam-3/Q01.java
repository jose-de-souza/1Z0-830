// objective: Working with Streams and Lambda Expressions
// key: A, D
// expect: does not compile
// message: Unexpected @FunctionalInterface annotation
// message: 3 errors
public class Q01 {
    @FunctionalInterface
    interface A {
        int apply(int value);

        default int twice(int value) {
            return apply(apply(value));
        }
    }

    @FunctionalInterface
    interface B {
        int apply(int value);

        int undo(int value);
    }

    @FunctionalInterface
    interface C {
        default int apply(int value) {
            return value;
        }
    }

    @FunctionalInterface
    interface D {
        int apply(int value);

        boolean equals(Object other);

        static D same() {
            return value -> value;
        }
    }

    @FunctionalInterface
    static abstract class E {
        abstract int apply(int value);
    }

    public static void main(String[] args) {
        A a = value -> value + 1;
        System.out.println(a.twice(1) + D.same().apply(5));
    }
}
