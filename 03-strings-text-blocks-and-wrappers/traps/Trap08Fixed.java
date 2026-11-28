// expect: output
// > 5 items, 5 labels
public class Trap08Fixed {
    public static void main(String[] args) {
        int boxes = 2;
        int loose = 3;
        System.out.println(boxes + loose + " items, " + (boxes + loose) + " labels");
    }
}
