// expect: output
// > 10 6
public class Q08 {
    static class Box {
        int size = 2;

        {
            size *= 3;
        }

        Box() {
            this(4);
            size++;
        }

        Box(int extra) {
            size += extra;
        }

        {
            size -= 1;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Box().size + " " + new Box(1).size);
    }
}
