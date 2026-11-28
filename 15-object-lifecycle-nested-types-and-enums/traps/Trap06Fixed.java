// expect: output
// > EAST/KB-21
public class Trap06Fixed {
    private String warehouse = "EAST";

    static class Label {
        String print(Trap06Fixed owner) {
            return owner.warehouse + "/KB-21";
        }
    }

    public static void main(String[] args) {
        System.out.println(new Label().print(new Trap06Fixed()));
    }
}
