// expect: output
// > main ctor1 ctor5 static 5 1
public class Q08 {
    enum Level {
        LOW(1), HIGH(5);

        static {
            System.out.print("static ");
        }

        final int weight;

        Level(int weight) {
            this.weight = weight;
            System.out.print("ctor" + weight + " ");
        }
    }

    public static void main(String[] args) {
        System.out.print("main ");
        Level level = Level.HIGH;
        System.out.print(level.weight + " ");
        System.out.println(Level.LOW.weight);
    }
}
