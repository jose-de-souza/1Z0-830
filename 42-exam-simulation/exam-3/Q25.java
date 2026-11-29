// objective: Handling Date, Time, Text, Numeric and Boolean Values
// key: A
// expect: output
// > -1.0 3 true 2.0 8.0 2 NaN
public class Q25 {
    public static void main(String[] args) {
        System.out.println(Math.floor(-0.5) + " " + Math.round(2.5) + " " + (Math.abs(Integer.MIN_VALUE) < 0) + " "
                + Math.max(1, 2.0) + " " + Math.pow(2, 3) + " " + Math.floorMod(-7, 3) + " " + Math.sqrt(-1));
    }
}
