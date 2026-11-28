// expect: does not compile
// message: incompatible types: String cannot be converted to int
// message: 1 error
public class Q09 {
    public static void main(String[] args) {
        int price = 5;
        String label = "Price: ";
        double half = price / 2;
        int total = label + price;
        System.out.println(total + " " + half);
    }
}
