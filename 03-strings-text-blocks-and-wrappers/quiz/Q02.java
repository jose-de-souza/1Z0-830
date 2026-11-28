// expect: output
// > Keyboard ,12 1 15 -1
public class Q02 {
    public static void main(String[] args) {
        String row = "KB-21,Keyboard,12";
        int first = row.indexOf(',');
        int second = row.indexOf(',', first + 1);
        String name = row.substring(first + 1, second);
        String rest = row.substring(second);
        char before = row.charAt(first - 1);
        System.out.println(name + " " + rest + " " + before + " " + row.lastIndexOf('1') + " " + row.indexOf("x"));
    }
}
