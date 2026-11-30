// objective: Using Object-Oriented Concepts in Java
// key: A
// expect: output
// > 1 2 hi! w 9
public class Q32 {
    static void change(int number, int[] values, StringBuilder text, String word, int... more) {
        number++;
        values[0]++;
        values = new int[] {50};
        text.append("!");
        text = new StringBuilder("new");
        word += "?";
        more[0] = 9;
    }

    public static void main(String[] args) {
        int number = 1;
        int[] values = {1};
        StringBuilder text = new StringBuilder("hi");
        String word = "w";
        int[] extra = {0};
        change(number, values, text, word, extra);
        System.out.println(number + " " + values[0] + " " + text + " " + word + " " + extra[0]);
    }
}
