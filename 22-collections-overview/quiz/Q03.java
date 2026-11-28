// expect: output
// > false false true true 3
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Q03 {
    static class Tag {
        final String name;

        Tag(String name) {
            this.name = name;
        }

        @Override
        public int hashCode() {
            return 42;
        }
    }

    record Label(String name) {
    }

    public static void main(String[] args) {
        List<Object> list = new ArrayList<>(List.of(new Tag("x"), new Label("x")));
        Set<Object> set = new HashSet<>(list);
        set.add(new Tag("x"));
        set.add(new Label("x"));
        System.out.println(list.contains(new Tag("x")) + " " + set.contains(new Tag("x")) + " "
                + list.contains(new Label("x")) + " " + set.contains(new Label("x")) + " " + set.size());
    }
}
