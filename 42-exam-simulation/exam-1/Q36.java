// objective: Controlling Program Flow
// key: C
// expect: output
// > AB B CF F
public class Q36 {
    static String grade(int points) {
        String text = "";
        switch (points / 10) {
            case 10:
            case 9:
                text += "A";
            case 8:
                text += "B";
                break;
            case 7:
                text += "C";
            default:
                text += "F";
        }
        return text;
    }

    public static void main(String[] args) {
        System.out.println(grade(100) + " " + grade(85) + " " + grade(71) + " " + grade(20));
    }
}
