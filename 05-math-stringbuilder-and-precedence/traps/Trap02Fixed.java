// expect: output
// > 4
public class Trap02Fixed {
    public static void main(String[] args) {
        int shelves = 5;
        int current = 0;
        int previous = Math.floorMod(current - 1, shelves);
        System.out.println(previous);
    }
}
