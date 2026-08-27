import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ExamConventionsExample {
    sealed interface Result permits Success, Failure {
    }

    record Success(String value) implements Result {
    }

    record Failure(String reason) implements Result {
    }

    static String describe(Result result) {
        return switch (result) {
            case Success(String value) -> value;
            case Failure(String reason) -> "error: " + reason;
        };
    }

    public static void main(String[] arguments) {
        List<Result> results = List.of(new Success("21"), new Failure("missing"));
        Map<Boolean, List<String>> messages = results.stream()
                .map(ExamConventionsExample::describe)
                .collect(Collectors.partitioningBy(message -> message.startsWith("error")));
        System.out.println(messages);
    }
}