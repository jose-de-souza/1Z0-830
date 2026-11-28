// expect: output
// > 981a
// > 1anull
// > null98
public class Q04 {
    public static void main(String[] args) {
        int count = 1;
        char aisle = 'a';
        String note = null;
        System.out.println(count + aisle + "" + count + aisle);
        System.out.println("" + count + aisle + note);
        note += count + aisle;
        System.out.println(note);
    }
}
