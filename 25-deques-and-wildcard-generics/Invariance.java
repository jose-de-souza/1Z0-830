import java.util.ArrayList;
import java.util.List;

/** Shows that a List of Integer is not a List of Number, and why. */
public class Invariance {
    static double sumOfNumbers(List<Number> numbers) {
        double sum = 0;
        for (Number number : numbers) {
            sum += number.doubleValue();
        }
        return sum;
    }

    static double sumOfAny(List<? extends Number> numbers) {
        double sum = 0;
        for (Number number : numbers) {
            sum += number.doubleValue();
        }
        return sum;
    }

    public static void main(String[] args) {
        List<Integer> integers = new ArrayList<>(List.of(1, 2, 3));
        List<Number> numbers = new ArrayList<>();
        numbers.add(1);
        numbers.add(2.5);
        numbers.addAll(integers);

        Number single = integers.get(0);
        System.out.println(single + " " + numbers + " " + sumOfNumbers(numbers));
        System.out.println(sumOfAny(integers) + " " + sumOfAny(numbers) + " " + sumOfAny(List.of(1.5, 2.5)));

        Integer[] integerArray = {1, 2, 3};
        Number[] numberArray = integerArray;
        try {
            numberArray[0] = 2.5;
        } catch (ArrayStoreException problem) {
            System.out.println("arrays allow the assignment and fail when the program runs");
        }
    }
}
