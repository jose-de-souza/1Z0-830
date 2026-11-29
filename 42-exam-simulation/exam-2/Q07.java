// objective: Using Object-Oriented Concepts in Java
// key: C
// expect: output
// > 7 2
import java.util.ArrayList;
import java.util.List;

public class Q07 {
    static final class Money {
        private final int[] parts;
        private final List<String> notes;

        Money(int[] parts, List<String> notes) {
            this.parts = parts.clone();
            this.notes = notes;
        }

        int first() {
            return parts[0];
        }

        int[] parts() {
            return parts;
        }

        int notes() {
            return notes.size();
        }
    }

    public static void main(String[] args) {
        int[] raw = {1, 2};
        List<String> notes = new ArrayList<>(List.of("a"));
        Money money = new Money(raw, notes);
        raw[0] = 9;
        notes.add("b");
        money.parts()[0] = 7;
        System.out.println(money.first() + " " + money.notes());
    }
}
