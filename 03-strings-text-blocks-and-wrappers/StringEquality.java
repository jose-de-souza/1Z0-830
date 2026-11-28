/** Shows when two String references refer to the same object. */
public class StringEquality {
    public static void main(String[] args) {
        String literal = "KB-21";
        String sameLiteral = "KB-21";
        String constant = "KB-" + 21;
        String prefix = "KB-";
        String built = prefix + 21;
        String created = new String("KB-21");

        System.out.println("two literals: " + (literal == sameLiteral));
        System.out.println("constant expression: " + (literal == constant));
        System.out.println("built at run time: " + (literal == built));
        System.out.println("new String: " + (literal == created));
        System.out.println("equals: " + literal.equals(built) + " " + literal.equals(created));
        System.out.println("intern: " + (literal == built.intern()));
    }
}
