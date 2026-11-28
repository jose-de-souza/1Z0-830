// expect: output
// > 6
public class Q08 {
    static class Meter {
        int reading = start();
        int offset = 5;

        Meter() {
            reading += offset;
        }

        int start() {
            return offset + 1;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Meter().reading);
    }
}
