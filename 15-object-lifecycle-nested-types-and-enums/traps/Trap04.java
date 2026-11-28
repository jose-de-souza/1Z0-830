// expect: does not compile
// message: non-static variable this cannot be referenced from a static context
public class Trap04 {
    class Label {
        String text = "KB-21";
    }

    public static void main(String[] args) {
        Label label = new Label();
        System.out.println(label.text);
    }
}
