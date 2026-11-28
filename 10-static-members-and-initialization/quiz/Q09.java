// expect: output
// > main declared A hi B end 3true
public class Q09 {
    static class A {
        static {
            System.out.print("A ");
        }

        static void hi() {
            System.out.print("hi ");
        }
    }

    static class B {
        static int x = 1;

        static {
            System.out.print("B ");
        }
    }

    public static void main(String[] args) {
        System.out.print("main ");
        A none = null;
        B[] several = new B[2];
        System.out.print("declared ");
        A.hi();
        int y = B.x + several.length;
        System.out.println("end " + y + (none == null));
    }
}
