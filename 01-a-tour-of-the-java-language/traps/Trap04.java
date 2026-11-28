// expect: throws java.lang.ArrayIndexOutOfBoundsException
public class Trap04 {
    public static void main(String[] args) {
        String[] snacks = {"popcorn", "chocolate", "apples"};
        System.out.println(snacks[3]);
    }
}
