// expect: does not compile
// message: Collections.sort(labels);
// message: Comparator<Label> d = Comparator.comparing(label -> label.text()).reversed();
// message: Label f = Collections.max(labels);
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;

public class Q09 {
    record Label(String text) {
    }

    public static void main(String[] args) {
        List<Label> labels = new ArrayList<>(List.of(new Label("b"), new Label("a")));
        TreeSet<Label> a = new TreeSet<>();
        Collections.sort(labels);
        labels.sort(null);
        Comparator<Label> d = Comparator.comparing(label -> label.text()).reversed();
        Comparator<Label> e = Comparator.comparing(Label::text).reversed();
        Label f = Collections.max(labels);
        Label g = Collections.max(labels, e);
        System.out.println("" + a + d + f + g);
    }
}
