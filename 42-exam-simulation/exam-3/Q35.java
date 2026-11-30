// objective: Handling Exceptions
// key: B
// expect: output
// > first:NumberFormatException second:NoClassDefFoundError
public class Q35 {
    static class Config {
        static final int SIZE = Integer.parseInt("x1");

        static void touch() {
        }
    }

    public static void main(String[] args) {
        try {
            Config.touch();
        } catch (ExceptionInInitializerError e) {
            System.out.print("first:" + e.getCause().getClass().getSimpleName());
        }
        try {
            Config.touch();
        } catch (NoClassDefFoundError e) {
            System.out.println(" second:" + e.getClass().getSimpleName());
        }
    }
}
