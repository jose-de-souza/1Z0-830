/** Shows when finally runs and what it can do to the result of a method. */
public class FinallyFlow {
    static void run(String text) {
        try {
            System.out.print("try ");
            Integer.parseInt(text);
            System.out.print("parsed ");
        } catch (NumberFormatException problem) {
            System.out.print("catch ");
        } finally {
            System.out.print("finally ");
        }
        System.out.println("end");
    }

    static int savedValue() {
        int number = 1;
        try {
            return number;
        } finally {
            number = 2;
            System.out.print("finally sets " + number + ", method returns ");
        }
    }

    @SuppressWarnings("finally")
    static int replacedValue() {
        try {
            return 1;
        } finally {
            return 2;
        }
    }

    @SuppressWarnings("finally")
    static int swallowed() {
        try {
            throw new IllegalStateException("lost");
        } finally {
            return 3;
        }
    }

    @SuppressWarnings("finally")
    static void replacedException() {
        try {
            throw new IllegalStateException("from try");
        } finally {
            throw new IllegalArgumentException("from finally");
        }
    }

    public static void main(String[] args) {
        run("42");
        run("x");
        System.out.println(savedValue());
        System.out.println(replacedValue());
        System.out.println(swallowed());
        try {
            replacedException();
        } catch (RuntimeException problem) {
            System.out.println(problem.getMessage());
        }
    }
}
