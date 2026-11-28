// expect: output
// > packing box 3
public class Trap01 {
    public static void main(String[] args) {
        int box;
        for (box = 0; box < 3; box++); {
            System.out.println("packing box " + box);
        }
    }
}
