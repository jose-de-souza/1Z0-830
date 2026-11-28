import java.util.List;

/** Shows what the arguments of reduce must fulfil, and what happens in a parallel stream if they do not. */
public class ReductionLaws {
    public static void main(String[] args) {
        List<Integer> numbers = List.of(1, 2, 3, 4);

        int sequentialSum = numbers.stream().reduce(0, Integer::sum);
        int parallelSum = numbers.parallelStream().reduce(0, Integer::sum);
        System.out.println("identity 0:    " + sequentialSum + " " + (sequentialSum == parallelSum));

        int sequentialTen = numbers.stream().reduce(10, Integer::sum);
        int parallelTen = numbers.parallelStream().reduce(10, Integer::sum);
        System.out.println("identity 10:   " + sequentialTen + " " + (sequentialTen == parallelTen));

        int sequentialMinus = numbers.stream().reduce(0, (left, right) -> left - right);
        int parallelMinus = numbers.parallelStream().reduce(0, (left, right) -> left - right);
        System.out.println("subtraction:   " + sequentialMinus + " " + (sequentialMinus == parallelMinus));

        List<String> words = List.of("kb", "mouse", "hub");
        int letters = words.stream().reduce(0, (total, word) -> total + word.length(), Integer::sum);
        int parallelLetters = words.parallelStream()
                .reduce(0, (total, word) -> total + word.length(), Integer::sum);
        System.out.println("three-argument: " + letters + " " + (letters == parallelLetters));

        String joined = words.parallelStream().reduce("", String::concat);
        System.out.println("concatenation: " + joined);
    }
}
