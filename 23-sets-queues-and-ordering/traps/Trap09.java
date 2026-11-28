// expect: does not compile
// message: no suitable method found for sort(List<Label>)
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Trap09 {
    record Label(String text) {
    }

    public static void main(String[] args) {
        List<Label> labels = new ArrayList<>(List.of(new Label("b"), new Label("a")));
        Collections.sort(labels);
        System.out.println(labels.get(0).text());
    }
}
