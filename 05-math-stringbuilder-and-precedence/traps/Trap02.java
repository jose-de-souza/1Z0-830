// expect: output
// > -1
public class Trap02 {
    public static void main(String[] args) {
        int shelves = 5;
        int current = 0;
        int previous = (current - 1) % shelves;
        System.out.println(previous);
    }
}
