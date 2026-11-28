// expect: output
// > packing box 0
// > packing box 1
// > packing box 2
public class Trap01Fixed {
    public static void main(String[] args) {
        int box;
        for (box = 0; box < 3; box++) {
            System.out.println("packing box " + box);
        }
    }
}
