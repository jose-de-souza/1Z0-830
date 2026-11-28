// expect: output
// > made by the caller
public class Trap06Fixed {
    static class Box<T> {
        private final T content;

        Box(T content) {
            this.content = content;
        }

        T open() {
            return content;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Box<>("made by the caller").open());
    }
}
