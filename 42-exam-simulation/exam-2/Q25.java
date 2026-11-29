// objective: Working with Arrays and Collections
// key: D
// expect: output
// > zya3U[z]
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Q25 {
    public static void main(String[] args) {
        String[] array = {"b", "a"};
        List<String> view = Arrays.asList(array);
        view.set(0, "z");
        List<String> copy = new ArrayList<>(view);
        copy.add("c");
        List<String> fixed = List.of(array);
        array[1] = "y";
        String text = array[0] + view.get(1) + fixed.get(1) + copy.size();
        try {
            view.add("q");
        } catch (UnsupportedOperationException e) {
            text += "U";
        }
        copy.subList(1, 3).clear();
        System.out.println(text + copy);
    }
}
