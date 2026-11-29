// expect: output
// > KB21
public class Trap03Fixed {
    static class Joiner {
        @SafeVarargs
        final <T> String join(T... items) {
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
