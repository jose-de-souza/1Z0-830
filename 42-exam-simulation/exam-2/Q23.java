// objective: Using Object-Oriented Concepts in Java
// key: D
// expect: output
// > F-object P-string F-object F-integer
public class Q23 {
    static class Printer {
        String print(Object value) {
            return "P-object";
        }

        String print(String value) {
            return "P-string";
        }
    }

    static class Fancy extends Printer {
        @Override
        String print(Object value) {
            return "F-object";
        }

        String print(Integer value) {
            return "F-integer";
        }
    }

    public static void main(String[] args) {
        Printer printer = new Fancy();
        Object text = "x";
        System.out.println(printer.print(text) + " " + printer.print("x") + " " + printer.print(5) + " "
                + ((Fancy) printer).print(5));
    }
}
