// expect: output
// > labels: 8
public class Trap08Fixed {
    public static void main(String[] args) {
        int boxes = 2;
        System.out.println("labels: " + (boxes * 2 + 1 + boxes + 1));
    }
}
