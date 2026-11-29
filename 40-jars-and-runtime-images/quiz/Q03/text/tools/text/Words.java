package tools.text;

import extra.Upper;

public class Words {
    private Words() {
    }

    public static String first(String text) {
        return Upper.of(text.strip().split(" ")[0]);
    }
}
