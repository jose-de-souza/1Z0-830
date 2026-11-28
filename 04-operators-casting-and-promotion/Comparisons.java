/** Shows comparison and logical operators on mixed types. */
public class Comparisons {
    public static void main(String[] args) {
        System.out.println((5 == 5.0) + " " + ('a' == 97) + " " + (10L == 10) + " " + (0.1 + 0.2 == 0.3));
        System.out.println((5 >= 5) + " " + (3 != 4) + " " + ('a' < 'b'));

        int quantity = 5;
        boolean inRange = 1 <= quantity && quantity <= 10;
        System.out.println(inRange + " " + !(quantity > 3) + " " + (quantity % 2 == 0 || quantity > 4));
        System.out.println((true || false && false) + " " + ((true || false) && false));
    }
}
