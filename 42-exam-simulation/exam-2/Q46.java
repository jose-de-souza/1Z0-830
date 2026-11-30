// objective: Working with Streams and Lambda Expressions
// key: A
// expect: output
// > Stats[count=4, max=9] 24 6.0 3
import java.util.Comparator;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.stream.Collectors;

public class Q46 {
    record Stats(long count, int max) {
    }

    public static void main(String[] args) {
        List<Integer> numbers = List.of(4, 9, 2, 9);
        Stats stats = numbers.stream().collect(Collectors.teeing(
                Collectors.counting(),
                Collectors.maxBy(Comparator.<Integer>naturalOrder()),
                (count, max) -> new Stats(count, max.orElse(0))));
        IntSummaryStatistics summary = numbers.stream().mapToInt(Integer::intValue).summaryStatistics();
        System.out.println(stats + " " + summary.getSum() + " " + summary.getAverage() + " "
                + numbers.stream().collect(Collectors.toSet()).size());
    }
}
