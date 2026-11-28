// expect: output
// > NONE
public class Trap05Fixed {
    static class Label {
        final String code;

        Label(String code) {
            this.code = code;
        }

        Label() {
            this.code = "NONE";
        }
    }

    public static void main(String[] args) {
        System.out.println(new Label().code);
    }
}
