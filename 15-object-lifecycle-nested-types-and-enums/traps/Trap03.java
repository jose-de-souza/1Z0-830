// expect: output
// > false true
public class Trap03 {
    static class Tag {
        final String code;

        Tag(String code) {
            this.code = code;
        }
    }

    public static void main(String[] args) {
        String text = "" + new Tag("KB");
        System.out.println(text.equals("KB") + " " + text.contains("Tag@"));
    }
}
