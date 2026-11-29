import java.util.ArrayList;
import java.util.List;

public class SuppressRule {
    // A raw type, as code from before Java 5 has it. Using it warns twice.
    @SuppressWarnings("rawtypes")
    static List legacyCodes() {
        List codes = new ArrayList();
        fill(codes);
        return codes;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    static void fill(List codes) {
        codes.add("KB-21");
        codes.add("MS-10");
    }

    public static void main(String[] args) {
        // The annotation on a local variable covers this one statement only.
        @SuppressWarnings("unchecked")
        List<String> codes = legacyCodes();
        System.out.println(codes);

        @SuppressWarnings("unused")
        int notRead = 5;

        // The warnings are gone; what they warned of is still there.
        @SuppressWarnings("unchecked")
        List<Integer> numbers = legacyCodes();
        System.out.println(numbers.size());
        try {
            Integer first = numbers.get(0);
            System.out.println(first);
        } catch (ClassCastException e) {
            System.out.println("ClassCastException");
        }
    }
}
