// expect: output
// > KB-21
public class Trap04Fixed {
    class Label {
        String text = "KB-21";
    }

    public static void main(String[] args) {
        Trap04Fixed outer = new Trap04Fixed();
        Label label = outer.new Label();
        System.out.println(label.text);
    }
}
