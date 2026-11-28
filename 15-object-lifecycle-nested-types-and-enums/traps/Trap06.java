// expect: does not compile
// message: non-static variable warehouse cannot be referenced from a static context
public class Trap06 {
    private String warehouse = "EAST";

    static class Label {
        String print() {
            return warehouse + "/KB-21";
        }
    }

    public static void main(String[] args) {
        System.out.println(new Label().print());
    }
}
