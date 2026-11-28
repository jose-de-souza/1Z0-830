// expect: output
// > true false false false
public class Q02 {
    static class Tag {
        final String value;

        Tag(String value) {
            this.value = value;
        }

        public boolean equals(Tag other) {
            return value.equals(other.value);
        }
    }

    public static void main(String[] args) {
        Tag a = new Tag("x");
        Tag b = new Tag("x");
        Object o = b;
        System.out.println(a.equals(b) + " " + a.equals(o) + " " + o.equals(a) + " " + java.util.Objects.equals(a, b));
    }
}
