// objective: Using Object-Oriented Concepts in Java
// key: E
// expect: output
// > false false 1
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class Q11 {
    static class Tag {
        String name;

        Tag(String name) {
            this.name = name;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Tag tag && name.equals(tag.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name);
        }
    }

    public static void main(String[] args) {
        Set<Tag> tags = new HashSet<>();
        Tag tag = new Tag("new");
        tags.add(tag);
        tag.name = "sale";
        System.out.println(tags.contains(tag) + " " + tags.contains(new Tag("new")) + " " + tags.size());
    }
}
