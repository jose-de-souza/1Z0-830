// objective: Handling Date, Time, Text, Numeric and Boolean Values
// key: A
// expect: output
// > #stock true false true true
public class Q18 {
    public static void main(String[] args) {
        StringBuilder first = new StringBuilder("stock");
        StringBuilder second = first.append("-21").insert(0, "#");
        second.reverse().delete(0, 3).reverse();
        StringBuilder third = new StringBuilder("#stock");
        System.out.println(first + " " + (first == second) + " " + first.equals(third) + " "
                + (first.compareTo(third) == 0) + " " + first.toString().equals(third.toString()));
    }
}
