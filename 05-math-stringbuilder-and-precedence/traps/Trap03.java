// expect: output
// > false
public class Trap03 {
    public static void main(String[] args) {
        StringBuilder first = new StringBuilder("KB-21");
        StringBuilder second = new StringBuilder("KB-21");
        System.out.println(first.equals(second));
    }
}
