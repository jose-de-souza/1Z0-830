// expect: output
// > a a!# true
public class Q06 {
    static void change(String text, StringBuilder builder) {
        text = text + "!";
        text.concat("?");
        builder.append("!");
        builder = new StringBuilder("new");
        builder.append("?");
    }

    public static void main(String[] args) {
        String text = "a";
        StringBuilder builder = new StringBuilder("a");
        StringBuilder alias = builder;
        change(text, builder);
        alias.append("#");
        System.out.println(text + " " + builder + " " + (alias == builder));
    }
}
