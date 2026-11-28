// expect: output
// > true
public class Trap03Fixed {
    public static void main(String[] args) {
        StringBuilder first = new StringBuilder("KB-21");
        StringBuilder second = new StringBuilder("KB-21");
        System.out.println(first.compareTo(second) == 0);
    }
}
