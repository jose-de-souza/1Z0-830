/**
 * Demonstrates the class that the Java launcher locates and executes.
 *
 * <p>The {@code java JavaProgramExample} command invokes {@link #main(String[])}.
 * The program then reads its input array and writes two lines to standard output.</p>
 */
public class JavaProgramExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
    * was sent to another method.
     */
    /**
     * Receives command-line text from the launcher and reports how many values arrived.
     *
     * @param arguments input values supplied after the class name; never {@code null}
     */
    public static void main(String[] arguments) {
        // Execution begins here after the JVM loads and initializes this class.
        System.out.println("Java source compiled and executed");

        // Data flow: the launcher supplies the array, and length produces its element count.
        System.out.println("Arguments received: " + arguments.length);
    }
}