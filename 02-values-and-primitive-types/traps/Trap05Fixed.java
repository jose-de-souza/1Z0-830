// expect: output
// > 0
public class Trap05Fixed {
    public static void main(String[] args) {
        int boxes = 0;
        int perBox = boxes == 0 ? 0 : 10 / boxes;
        System.out.println(perBox);
    }
}
