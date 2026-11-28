// expect: does not compile
// message: non-static type variable T cannot be referenced from a static context
public class Trap07 {
    static class Box<T> {
        static T shared;
        T content;
    }

    public static void main(String[] args) {
        System.out.println(new Box<String>().content);
    }
}
