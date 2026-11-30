// objective: Using Object-Oriented Concepts in Java
// key: E
// expect: does not compile
// message: Copier is not abstract and does not override abstract method name() in Device
public class Q20 {
    interface Printer {
        default String name() {
            return "printer";
        }
    }

    interface Scanner {
        default String name() {
            return "scanner";
        }
    }

    static abstract class Device {
        public abstract String name();
    }

    static class Copier extends Device implements Printer, Scanner {
    }

    public static void main(String[] args) {
        System.out.println(new Copier().name());
    }
}
