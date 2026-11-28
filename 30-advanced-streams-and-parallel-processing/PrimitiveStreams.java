import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

/** Works with streams of int, long and double values. */
public class PrimitiveStreams {
    public static void main(String[] args) {
        IntStream fromValues = IntStream.of(8, 3, 5);
        IntStream fromRange = IntStream.rangeClosed(1, 4);
        IntStream fromObjects = Stream.of("kb", "mouse").mapToInt(String::length);
        System.out.println(fromValues.sum() + " " + fromRange.sum() + " " + fromObjects.sum() + " "
                + LongStream.range(0, 3).count() + " " + DoubleStream.of(1.5, 2.5).sum());

        OptionalInt max = IntStream.of(8, 3, 5).max();
        OptionalInt min = IntStream.of(8, 3, 5).min();
        OptionalDouble average = IntStream.of(8, 3, 5).average();
        System.out.println(max + " " + max.getAsInt() + " " + min.getAsInt() + " " + average.getAsDouble());
        System.out.println(IntStream.empty().sum() + " " + IntStream.empty().max() + " "
                + IntStream.empty().average() + " " + IntStream.empty().max().orElse(-1) + " "
                + IntStream.empty().count());

        IntSummaryStatistics statistics = IntStream.of(8, 3, 5).summaryStatistics();
        System.out.println(statistics.getCount() + " " + statistics.getSum() + " " + statistics.getMin() + " "
                + statistics.getMax() + " " + statistics.getAverage());

        Stream<Integer> boxed = IntStream.range(0, 3).boxed();
        Stream<String> objects = IntStream.range(0, 3).mapToObj(number -> "n" + number);
        List<Integer> doubled = IntStream.range(0, 3).map(number -> number * 2).boxed().toList();
        System.out.println(boxed.toList() + " " + objects.toList() + " " + doubled + " "
                + IntStream.range(0, 3).asDoubleStream().sum() + " "
                + IntStream.range(0, 3).mapToLong(number -> number * 10L).sum() + " "
                + DoubleStream.of(1.9, 2.9).mapToInt(value -> (int) value).sum());
    }
}
