// expect: does not compile
// message: modifier private not allowed here
// message: modifier protected not allowed here
// message: 2 errors
public class Q07 {
    public static void main(String[] args) {
        System.out.println("started");
    }
}

class A {
}

final class B {
}

private class C {
}

protected class D {
}

abstract class E {
}
