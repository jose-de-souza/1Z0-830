// expect: output
// > false
public class Trap08Fixed {
    public static void main(String[] args) {
        int options = 5;
        int express = 2;
        boolean hasExpress = (options & express) != 0;
        System.out.println(hasExpress);
    }
}
