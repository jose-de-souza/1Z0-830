// expect: output
// > 6 7 16 17
public class Q01 {
    static int count = 10;
    int level = 1;

    void run(int level) {
        level++;
        this.level += level;
        int count = Q01.count + level;
        {
            int extra = count;
            Q01.count = extra + 1;
        }
        System.out.println(level + " " + this.level + " " + count + " " + Q01.count);
    }

    public static void main(String[] args) {
        new Q01().run(5);
    }
}
