// expect: output
// > a
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Trap09Fixed {
    record Label(String text) {
    }

    public static void main(String[] args) {
        List<Label> labels = new ArrayList<>(List.of(new Label("b"), new Label("a")));
        labels.sort(Comparator.comparing(Label::text));
        System.out.println(labels.get(0).text());
    }
}
