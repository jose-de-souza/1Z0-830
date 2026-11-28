// expect: does not compile
// message: unexpected type
// message: found:    type parameter T
public class Trap06 {
    static class Box<T> {
        private T content = new T();

        T open() {
            return content;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Box<String>().open());
    }
}
