import java.util.Objects;

/** Shows what toString, equals and hashCode do by default and after overriding them. */
public class ObjectMethods {
    static class PlainTag {
        final String code;

        PlainTag(String code) {
            this.code = code;
        }
    }

    static final class Tag {
        private final String code;
        private final int shelf;

        Tag(String code, int shelf) {
            this.code = code;
            this.shelf = shelf;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Tag tag && code.equals(tag.code) && shelf == tag.shelf;
        }

        @Override
        public int hashCode() {
            return Objects.hash(code, shelf);
        }

        @Override
        public String toString() {
            return "Tag[" + code + ", shelf " + shelf + "]";
        }
    }

    public static void main(String[] args) {
        PlainTag plain = new PlainTag("KB");
        PlainTag plainTwin = new PlainTag("KB");
        System.out.println(plain.toString().startsWith("ObjectMethods$PlainTag@") + " " + plain.equals(plainTwin)
                + " " + plain.equals(plain));

        Tag tag = new Tag("KB", 3);
        Tag twin = new Tag("KB", 3);
        Tag other = new Tag("KB", 4);
        System.out.println(tag + " " + (tag == twin) + " " + tag.equals(twin) + " " + tag.equals(other));
        System.out.println((tag.hashCode() == twin.hashCode()) + " " + tag.equals(null) + " " + tag.equals("KB"));
    }
}
