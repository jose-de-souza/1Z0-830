// expect: does not compile
// message: C is not a functional interface
// message: D is not a functional interface
// message: F is not a functional interface
// message: 3 errors
public class Q02 {
    @FunctionalInterface
    interface A {
        void run();
    }

    @FunctionalInterface
    interface B {
        void run();

        default void twice() {
            run();
            run();
        }
    }

    @FunctionalInterface
    interface C {
        void run();

        void stop();
    }

    @FunctionalInterface
    interface D {
        default void run() {
        }
    }

    @FunctionalInterface
    interface E {
        void run();

        boolean equals(Object other);
    }

    @FunctionalInterface
    interface F extends A {
        void pause();
    }

    public static void main(String[] args) {
        A a = () -> System.out.println("compiled");
        a.run();
    }
}
