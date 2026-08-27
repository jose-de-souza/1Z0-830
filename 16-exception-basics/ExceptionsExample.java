import java.io.IOException;

/** Shows a custom checked exception and a legal multi-catch. */
public class ExceptionsExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
    * was sent to another method.
     */
    public static void main(String[] args) {
        String input = args.length == 0 ? "valid" : args[0];
        try {
            System.out.println(parse(input));
        } catch (IOException | InvalidInputException exception) {
            System.out.println("handled " + exception.getClass().getSimpleName()
                    + ": " + exception.getMessage());
        }
    }

    static String parse(String input) throws IOException, InvalidInputException {
        if (input.equals("io")) {
            throw new IOException("simulated I/O failure");
        }
        if (input.equals("invalid")) {
            throw new InvalidInputException("input is invalid");
        }
        return "parsed: " + input;
    }

    static final class InvalidInputException extends Exception {
        private static final long serialVersionUID = 1L;

        InvalidInputException(String message) {
            super(message);
        }
    }

}