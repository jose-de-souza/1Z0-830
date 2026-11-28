// expect: does not compile
// message: variable found might not have been initialized
public class Trap09 {
    public static void main(String[] args) {
        int found;
        int i = 0;
        while (i < 3) {
            found = i;
            i++;
        }
        System.out.println(found);
    }
}
