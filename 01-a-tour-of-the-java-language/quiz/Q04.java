// expect: output
// > 3 1
public class Q04 {
    public static void main(String[] args) {
        int number = 10;
        int steps = 0;
        while (number > 1) {
            number = number / 2;
            steps++;
        }
        System.out.println(steps + " " + number);
    }
}
