/** Shows parsing, boxing, unboxing and wrapper comparison. */
public class Wrappers {
    public static void main(String[] args) {
        int parsed = Integer.parseInt("21");
        Integer wrapped = Integer.valueOf("21");
        Integer boxed = parsed;
        int unboxed = wrapped;
        System.out.println(parsed + " " + wrapped + " " + boxed + " " + unboxed);

        Integer small = 127;
        Integer sameSmall = 127;
        Integer large = 128;
        Integer sameLarge = 128;
        System.out.println("127 == 127: " + (small == sameSmall));
        System.out.println("128 == 128: " + (large == sameLarge));
        System.out.println("128 equals 128: " + large.equals(sameLarge));
        System.out.println("Integer 128 == int 128: " + (large == 128));

        Long count = 21L;
        System.out.println("Long 21 equals Integer 21: " + count.equals(21));
        System.out.println("Long 21 equals long 21: " + count.equals(21L));

        System.out.println(Boolean.parseBoolean("TRUE") + " " + Boolean.parseBoolean("yes"));
        System.out.println(Double.parseDouble("2.50") + " " + Integer.parseInt("-7") + " " + Integer.parseInt("ff", 16));
        System.out.println(Integer.MAX_VALUE + " " + Integer.toString(255, 2) + " " + wrapped.doubleValue());

        Integer threshold = null;
        try {
            int value = threshold;
            System.out.println(value);
        } catch (NullPointerException e) {
            System.out.println("unboxing null threw NullPointerException");
        }
        try {
            Integer.parseInt("12 ");
        } catch (NumberFormatException e) {
            System.out.println("parsing \"12 \" threw NumberFormatException");
        }
    }
}
