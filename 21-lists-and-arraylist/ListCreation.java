import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Creates lists in the ways the exam uses. */
public class ListCreation {
    public static void main(String[] args) {
        List<String> empty = new ArrayList<>();
        ArrayList<String> withCapacity = new ArrayList<>(100);
        List<String> fixed = List.of("KB-21", "MS-10");
        List<String> copy = new ArrayList<>(fixed);
        List<String> fromArray = Arrays.asList("CB-7", "HD-5");
        System.out.println(empty + " " + empty.size() + " " + withCapacity.size() + " " + empty.isEmpty());
        System.out.println(fixed + " " + copy + " " + fromArray);

        copy.add("CB-7");
        System.out.println(fixed.size() + " " + copy.size());

        List<Integer> quantities = new ArrayList<>();
        quantities.add(8);
        quantities.add(Integer.valueOf(3));
        int first = quantities.get(0);
        System.out.println(first + quantities.get(1));

        var inferred = new ArrayList<String>();
        inferred.add("KB-21");
        var objects = new ArrayList<>();
        objects.add("KB-21");
        objects.add(21);
        System.out.println(inferred.get(0).length() + " " + objects);
    }
}
