// objective: Handling Exceptions
// key: C
// expect: output
// > abdye
public class Q43 {
    @SuppressWarnings("finally")
    static String run() {
        StringBuilder text = new StringBuilder();
        try {
            try {
                text.append("a");
                throw new IllegalStateException("x");
            } finally {
                text.append("b");
                throw new IllegalArgumentException("y");
            }
        } catch (IllegalStateException e) {
            text.append("c").append(e.getMessage());
        } catch (RuntimeException e) {
            text.append("d").append(e.getMessage());
        } finally {
            text.append("e");
        }
        return text.toString();
    }

    public static void main(String[] args) {
        System.out.println(run());
    }
}
