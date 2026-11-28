// expect: output
// > 7
public class Trap02Fixed {
    public static void main(String[] args) {
        int[] units = {2, 4, 1};
        int total = 0;
        for (int i = 0; i < units.length; i++) {
            total += units[i];
        }
        System.out.println(total);
    }
}
