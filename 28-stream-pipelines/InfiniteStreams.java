import java.util.stream.Stream;

/** Works with streams that have no end, and shows what makes them stop. */
public class InfiniteStreams {
    public static void main(String[] args) {
        System.out.println(Stream.iterate(1, number -> number + 1).limit(5).toList());

        System.out.println(Stream.iterate(1, number -> number + 1)
                .filter(number -> number % 2 == 0)
                .limit(3)
                .toList());

        System.out.println(Stream.iterate(1, number -> number + 1)
                .limit(3)
                .filter(number -> number % 2 == 0)
                .toList());

        System.out.println(Stream.iterate(1, number -> number + 1).anyMatch(number -> number > 100) + " "
                + Stream.iterate(1, number -> number + 1).findFirst().get() + " "
                + Stream.iterate(10, number -> number + 10).skip(2).findFirst().get() + " "
                + Stream.iterate(1, number -> number * 2).takeWhile(number -> number < 20).toList());

        int[] calls = {0};
        Stream.generate(() -> ++calls[0]).limit(4).forEach(number -> { });
        System.out.println(calls[0]);
    }
}
