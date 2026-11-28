// expect: does not compile
// message: T second = new T();
// message: static T shared;
// message: T[] made = new T[2];
// message: 3 errors
import java.util.ArrayList;
import java.util.List;

public class Q07 {
    static class Shelf<T> {
        T first;
        T second = new T();
        static T shared;
        List<T> items = new ArrayList<>();
        T[] slots;
        T[] made = new T[2];

        T pick(int index) {
            return items.get(index);
        }
    }

    public static void main(String[] args) {
        System.out.println(new Shelf<String>().first);
    }
}
