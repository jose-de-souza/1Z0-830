// objective: Working with Streams and Lambda Expressions
// key: B
// expect: output
// > 3 21 2 246 false
import java.util.List;

public class Q45 {
    public static void main(String[] args) {
        List<Integer> numbers = List.of(1, 2, 3, 4, 5, 6);
        int first = numbers.parallelStream().filter(n -> n > 2).findFirst().get();
        int sum = numbers.parallelStream().reduce(0, Integer::sum);
        List<Integer> doubled = numbers.parallelStream().map(n -> n * 2).toList();
        StringBuilder text = new StringBuilder();
        numbers.parallelStream().filter(n -> n % 2 == 0).forEachOrdered(text::append);
        System.out.println(first + " " + sum + " " + doubled.get(0) + " " + text + " "
                + numbers.parallelStream().sequential().isParallel());
    }
}
