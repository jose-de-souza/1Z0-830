// expect: output
// > 10 15 12 5 -1
public class Q08 {
    static int score(char grade, int total) {
        switch (grade) {
            case 'A', 'B' -> total += 10;
            case 'C' -> {
                total += 5;
                if (total > 5) {
                    total *= 2;
                }
            }
            default -> total--;
        }
        return total;
    }

    public static void main(String[] args) {
        System.out.println(score('A', 0) + " " + score('B', 5) + " " + score('C', 1)
                + " " + score('C', 0) + " " + score('x', 0));
    }
}
