// expect: output
// > 012 stopped at 3
public class Trap03Fixed {
    public static void main(String[] args) {
        int i;
        for (i = 0; i < 3; i++) {
            System.out.print(i);
        }
        System.out.println(" stopped at " + i);
    }
}
