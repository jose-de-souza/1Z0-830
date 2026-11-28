// expect: throws java.lang.ArrayIndexOutOfBoundsException
public class Trap02 {
    public static void main(String[] args) {
        int[] units = {2, 4, 1};
        int total = 0;
        for (int i = 0; i <= units.length; i++) {
            total += units[i];
        }
        System.out.println(total);
    }
}
