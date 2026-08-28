/** Confirms which Java feature version executes the compiled class. */
public class ToolchainCheck {
    public static void main(String[] arguments) {
        int featureVersion = Runtime.version().feature();
        System.out.println("Java feature version: " + featureVersion);
        System.out.println("Arguments received: " + arguments.length);
    }
}