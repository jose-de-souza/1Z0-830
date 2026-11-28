// expect: output
// > chocolate 3 3 apples
public class Q06 {
    public static void main(String[] args) {
        String[] snacks = {"popcorn", "chocolate", "apples"};
        int count = 0;
        for (String snack : snacks) {
            count++;
        }
        System.out.println(snacks[1] + " " + snacks.length + " " + count + " " + snacks[snacks.length - 1]);
    }
}
