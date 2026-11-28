// expect: output
// > ADB B C DB
public class Q01 {
    static String trace(int code) {
        StringBuilder sb = new StringBuilder();
        switch (code) {
            case 1:
                sb.append("A");
            default:
                sb.append("D");
            case 2:
                sb.append("B");
                break;
            case 3:
                sb.append("C");
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        System.out.println(trace(1) + " " + trace(2) + " " + trace(3) + " " + trace(9));
    }
}
