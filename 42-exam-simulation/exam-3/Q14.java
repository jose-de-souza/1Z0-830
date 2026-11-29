// objective: Using Object-Oriented Concepts in Java
// key: A
// expect: output
// > 1 2 [Key:kb] true false
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class Q14 {
    static class Key {
        final String id;

        Key(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Key key && id.equalsIgnoreCase(key.id);
        }

        @Override
        public int hashCode() {
            return id.toLowerCase().hashCode();
        }

        @Override
        public String toString() {
            return "Key:" + id;
        }
    }

    public static void main(String[] args) {
        Map<Key, Integer> map = new HashMap<>();
        map.put(new Key("kb"), 1);
        map.put(new Key("KB"), 2);
        System.out.println(map.size() + " " + map.get(new Key("Kb")) + " " + map.keySet() + " "
                + Objects.equals(null, null) + " " + new Key("a").equals(null));
    }
}
