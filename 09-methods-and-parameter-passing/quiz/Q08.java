// expect: output
// > 21 35 37 false
public class Q08 {
    static int[] grow(int[] values) {
        values[0]++;
        values = new int[] {values[0], values[0] * 2};
        values[1]++;
        return values;
    }

    public static void main(String[] args) {
        int[] first = {1, 1};
        int[] second = grow(first);
        int[] third = grow(second);
        System.out.println(first[0] + "" + first[1] + " " + second[0] + "" + second[1]
                + " " + third[0] + "" + third[1] + " " + (second == third));
    }
}
