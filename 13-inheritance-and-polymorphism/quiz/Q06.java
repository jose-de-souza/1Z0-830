// expect: output
// > P-String F-Object F-Object F-Integer P-String
public class Q06 {
    static class Printer {
        String print(Object value) {
            return "P-Object";
        }

        String print(String value) {
            return "P-String";
        }
    }

    static class Fancy extends Printer {
        @Override
        String print(Object value) {
            return "F-Object";
        }

        String print(Integer value) {
            return "F-Integer";
        }
    }

    public static void main(String[] args) {
        Printer p = new Fancy();
        Fancy f = new Fancy();
        Object o = "text";
        System.out.println(p.print("text") + " " + p.print(o) + " " + p.print(5)
                + " " + f.print(5) + " " + f.print("text"));
    }
}
