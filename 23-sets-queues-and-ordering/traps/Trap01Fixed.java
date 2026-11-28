// expect: output
// > 1
import java.util.Comparator;
import java.util.Set;
import java.util.TreeSet;

public class Trap01Fixed {
    record Label(String text) {
    }

    public static void main(String[] args) {
        Set<Label> labels = new TreeSet<>(Comparator.comparing(Label::text));
        labels.add(new Label("fragile"));
        System.out.println(labels.size());
    }
}
