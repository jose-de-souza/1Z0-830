// objective: Using Object-Oriented Concepts in Java
// key: A
// expect: output
// > 07
public class Q22 {
    static class Base {
        Base() {
            print();
        }

        void print() {
            System.out.print("B");
        }
    }

    static class Derived extends Base {
        int value = 7;

        @Override
        void print() {
            System.out.print(value);
        }
    }

    public static void main(String[] args) {
        new Derived().print();
        System.out.println();
    }
}
