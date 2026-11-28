// expect: output
// > true false
public class Trap03Fixed {
    static class Tag {
        final String code;

        Tag(String code) {
            this.code = code;
        }

        @Override
        public String toString() {
            return code;
        }
    }

    public static void main(String[] args) {
        String text = "" + new Tag("KB");
        System.out.println(text.equals("KB") + " " + text.contains("Tag@"));
    }
}
