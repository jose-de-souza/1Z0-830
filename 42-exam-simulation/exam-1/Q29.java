// objective: Using Object-Oriented Concepts in Java
// key: D
// expect: output
// > msSiICiIC
public class Q29 {
    static class Counter {
        static int created = start("s");
        int id = start("i");

        static {
            System.out.print("S");
        }

        {
            System.out.print("I");
        }

        Counter() {
            System.out.print("C");
        }

        static int start(String text) {
            System.out.print(text);
            return 1;
        }
    }

    public static void main(String[] args) {
        System.out.print("m");
        new Counter();
        new Counter();
        System.out.println();
    }
}
