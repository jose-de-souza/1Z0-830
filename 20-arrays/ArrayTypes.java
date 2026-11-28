import java.util.Arrays;

/** Shows that an array of a subtype can be used as an array of its supertype, and what that costs. */
public class ArrayTypes {
    public static void main(String[] args) {
        String[] names = {"KB-21", "MS-10"};
        Object[] objects = names;
        Object single = names;
        System.out.println((objects == names) + " " + objects.getClass().getSimpleName() + " "
                + (single instanceof Object[]) + " " + (single instanceof String[]));

        objects[0] = "CB-7";
        System.out.println(Arrays.toString(names));

        try {
            objects[1] = Integer.valueOf(7);
        } catch (ArrayStoreException problem) {
            System.out.println("ArrayStoreException: " + problem.getMessage());
        }

        String[] back = (String[]) objects;
        System.out.println(back[0].length());

        Object[] plain = {"KB-21", 7};
        try {
            String[] wrong = (String[]) plain;
            System.out.println(wrong.length);
        } catch (ClassCastException problem) {
            System.out.println("ClassCastException");
        }

        int[] numbers = {1, 2};
        Object alsoAnObject = numbers;
        System.out.println(alsoAnObject instanceof int[]);
    }
}
