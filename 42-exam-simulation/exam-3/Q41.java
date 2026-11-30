// objective: Working with Arrays and Collections
// key: B
// expect: output
// > [15, 20, 30, 40] 2 false
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;

public class Q41 {
    public static void main(String[] args) {
        List<Integer> list = new ArrayList<>(List.of(4, 1, 3, 2));
        list.removeIf(number -> number % 2 == 0);
        list.replaceAll(number -> number * 10);
        list.add(0, 20);
        ListIterator<Integer> iterator = list.listIterator();
        while (iterator.hasNext()) {
            int value = iterator.next();
            if (value == 10) {
                iterator.set(15);
            }
            if (value == 30) {
                iterator.add(40);
            }
        }
        list.sort(null);
        System.out.println(list + " " + list.indexOf(30) + " " + list.contains(10));
    }
}
