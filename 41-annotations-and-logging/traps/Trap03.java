// expect: does not compile
// message: Invalid SafeVarargs annotation. Instance method <T>join(T...) is neither final nor private.
public class Trap03 {
    static class Joiner {
        @SafeVarargs
        <T> String join(T... items) {
            StringBuilder text = new StringBuilder();
            for (T item : items) {
                text.append(item);
            }
            return text.toString();
        }
    }

    public static void main(String[] args) {
        System.out.println(new Joiner().join("KB", 21));
    }
}
