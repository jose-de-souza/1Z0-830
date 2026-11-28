// expect: throws java.lang.StringIndexOutOfBoundsException
// > 2x4 x4 3 2 4
// > 2
public class Q08 {
    public static void main(String[] args) {
        StringBuilder sb = new StringBuilder("12345");
        sb.deleteCharAt(0);
        sb.setCharAt(1, 'x');
        String part = sb.substring(1, 3);
        sb.setLength(3);
        System.out.println(sb + " " + part + " " + sb.length() + " " + sb.indexOf("4") + " " + sb.charAt(2));
        sb.delete(1, 10);
        System.out.println(sb);
        sb.insert(2, "!");
        System.out.println(sb);
    }
}
