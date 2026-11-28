// expect: output
// > no file is touched here
public class Trap02Fixed {
    public static void main(String[] args) {
        try {
            System.out.println("no file is touched here");
        } catch (Exception problem) {
            System.out.println("caught");
        }
    }
}
