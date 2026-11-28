// expect: does not compile
// message: unreachable statement
public class Trap04 {
    public static void main(String[] args) {
        int scans = 0;
        while (true) {
            scans++;
            break;
            System.out.println("scanned");
        }
        System.out.println(scans);
    }
}
