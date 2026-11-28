// expect: throws java.lang.ClassCastException
import java.util.Set;
import java.util.TreeSet;

public class Trap01 {
    record Label(String text) {
    }

    public static void main(String[] args) {
        Set<Label> labels = new TreeSet<>();
        labels.add(new Label("fragile"));
        System.out.println(labels.size());
    }
}
