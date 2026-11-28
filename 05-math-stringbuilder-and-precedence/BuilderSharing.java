/** Shows what sharing a StringBuilder means, and how builders compare. */
public class BuilderSharing {
    public static void main(String[] args) {
        String text = "KB";
        StringBuilder builder = new StringBuilder("KB");
        StringBuilder alias = builder;
        StringBuilder copy = new StringBuilder(builder);

        addSuffix(text, builder);
        System.out.println(text + " " + builder + " " + alias + " " + copy);

        StringBuilder other = new StringBuilder("KB-21");
        System.out.println((builder == alias) + " " + (builder == other) + " " + builder.equals(other));
        System.out.println(builder.toString().equals(other.toString()) + " " + (builder.compareTo(other) == 0)
                + " " + "KB-21".contentEquals(builder) + " " + "KB-21".equals(builder.toString()));
    }

    static void addSuffix(String text, StringBuilder builder) {
        text += "-21";
        builder.append("-21");
    }
}
