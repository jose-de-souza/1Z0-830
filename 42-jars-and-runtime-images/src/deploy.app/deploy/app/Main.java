package deploy.app;

public class Main {
    public static void main(String[] arguments) {
        String target = arguments.length == 0 ? "runtime" : arguments[0];
        System.out.println("Hello, " + target);
    }
}