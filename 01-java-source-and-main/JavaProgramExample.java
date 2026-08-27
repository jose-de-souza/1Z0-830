/** Demonstrates the class and entry point used by the Java launcher. */
public class JavaProgramExample {
    /**
     * Reports that execution began and how many command-line values arrived.
     *
     * @param arguments input values supplied after the class name; never {@code null}
     */
    public static void main(String[] arguments) {
        System.out.println("Java source compiled and executed");
        System.out.println("Arguments received: " + arguments.length);
    }
}