// expect: output
// > 1 MEDIUM 3 -1 true true LARGE
public class Q07 {
    enum Size { SMALL, MEDIUM, LARGE }

    public static void main(String[] args) {
        Size size = Size.valueOf("MEDIUM");
        System.out.println(size.ordinal() + " " + size.name() + " " + Size.values().length + " "
                + size.compareTo(Size.LARGE) + " " + (size == Size.MEDIUM) + " " + size.equals(Size.MEDIUM)
                + " " + Size.LARGE);
    }
}
