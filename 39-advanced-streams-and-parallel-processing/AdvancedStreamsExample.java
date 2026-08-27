import java.util.ArrayList;
import java.util.IntSummaryStatistics;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Spliterator;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class AdvancedStreamsExample {
    public static void main(String[] arguments) {
        int sumOfSquares = IntStream.rangeClosed(1, 5)
                .map(value -> value * value)
                .sum();

        Stream<String> names = Stream.concat(
                Stream.of("Ada", "Grace", "Alan"),
                Stream.of("Linus", "Ada"));

        List<String> expandedNames = names
                .flatMap(name -> Stream.of(name, name.toUpperCase()))
                .toList();

        Map<Integer, Long> countsByLength = expandedNames.stream().collect(Collectors.groupingBy(
                String::length, LinkedHashMap::new, Collectors.counting()));
        Map<Character, List<String>> namesByInitial = expandedNames.stream().collect(Collectors.groupingBy(
                name -> Character.toUpperCase(name.charAt(0)), LinkedHashMap::new,
                Collectors.mapping(String::toLowerCase, Collectors.toList())));
        Map<Boolean, List<String>> byLength = expandedNames.stream()
                .collect(Collectors.partitioningBy(name -> name.length() <= 4));
        Map<Character, Map<Integer, Long>> nestedCounts = expandedNames.stream().collect(
                Collectors.groupingBy(name -> Character.toUpperCase(name.charAt(0)),
                        LinkedHashMap::new,
                        Collectors.groupingBy(String::length, LinkedHashMap::new,
                                Collectors.counting())));

        try {
            expandedNames.stream().collect(Collectors.toMap(String::length, name -> name));
        } catch (IllegalStateException exception) {
            System.out.println("toMap duplicate key=" + exception.getClass().getSimpleName());
        }

        Map<Integer, String> mergedByLength = expandedNames.stream().collect(Collectors.toMap(
                String::length, name -> name, (left, right) -> left + "|" + right,
                LinkedHashMap::new));

        int parallelTotal = IntStream.rangeClosed(1, 1_000)
                .parallel()
                .reduce(0, Integer::sum);

        OptionalInt maximum = IntStream.of(4, 9, 2).max();
        OptionalInt emptyMaximum = IntStream.empty().max();
        IntSummaryStatistics statistics = IntStream.of(4, 9, 2).summaryStatistics();

        Spliterator<String> right = List.of("A", "B", "C", "D").spliterator();
        Spliterator<String> left = right.trySplit();
        List<String> traversal = new ArrayList<>();
        if (left != null) left.forEachRemaining(traversal::add);
        right.forEachRemaining(traversal::add);

        System.out.println("sumOfSquares=" + sumOfSquares);
        System.out.println("grouping/counting=" + countsByLength);
        System.out.println("grouping/mapping=" + namesByInitial);
        System.out.println("partitioning=" + byLength);
        System.out.println("nested=" + nestedCounts);
        System.out.println("toMap merged=" + mergedByLength);
        System.out.println("parallelTotal=" + parallelTotal);
        System.out.println("primitive max=" + maximum.orElse(-1)
                + " empty=" + emptyMaximum.isEmpty() + " stats=" + statistics);
        System.out.println("spliterator ordered="
                + List.of("A", "B").spliterator().hasCharacteristics(Spliterator.ORDERED)
                + " traversal=" + traversal);
    }
}