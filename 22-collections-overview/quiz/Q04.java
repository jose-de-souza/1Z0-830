// expect: output
// > false false true false 1
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class Q04 {
    static class Box {
        int weight;

        Box(int weight) {
            this.weight = weight;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Box box && weight == box.weight;
        }

        @Override
        public int hashCode() {
            return Objects.hash(weight);
        }
    }

    public static void main(String[] args) {
        Box box = new Box(5);
        Set<Box> boxes = new HashSet<>();
        boxes.add(box);
        box.weight = 9;
        boolean first = boxes.contains(box);
        boolean second = boxes.contains(new Box(5));
        box.weight = 5;
        System.out.println(first + " " + second + " " + boxes.contains(box) + " " + boxes.add(new Box(5)) + " "
                + boxes.size());
    }
}
