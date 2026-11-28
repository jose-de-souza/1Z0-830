// expect: does not compile
// message: variable code might not have been initialized
public class Trap05 {
    static class Label {
        final String code;

        Label(String code) {
            this.code = code;
        }

        Label() {
        }
    }

    public static void main(String[] args) {
        System.out.println(new Label().code);
    }
}
