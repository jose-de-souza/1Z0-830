// expect: output
// > [50, 2, 30] true
import java.util.Arrays;

public class Q02 {
    static void restock(int[] stock) {
        stock[0] = 50;
        stock = new int[] {7, 7, 7};
        stock[1] = 60;
    }

    public static void main(String[] args) {
        int[] shelf = {1, 2, 3};
        int[] same = shelf;
        restock(shelf);
        same[2] = 30;
        System.out.println(Arrays.toString(shelf) + " " + (same == shelf));
    }
}
