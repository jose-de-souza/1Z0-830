// expect: does not compile
// message: call to this must be first statement in constructor
// message: 1 error
public class Q05 {
    static class Tag {
        static int next = 1;
        int id;
        String text;

        Tag() {
            this("none");
        }

        Tag(String text) {
            this(text, next++);
        }

        Tag(String text, int id) {
            this.text = text;
            this.id = id;
        }

        Tag(int id) {
            this.id = id;
            this("numbered");
        }
    }

    public static void main(String[] args) {
        System.out.println(new Tag().id + " " + new Tag("x").id);
    }
}
