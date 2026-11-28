// expect: output
// > 2
public class Trap09Fixed {
    public static void main(String[] args) {
        int found = -1;
        int i = 0;
        while (i < 3) {
            found = i;
            i++;
        }
        System.out.println(found);
    }
}
