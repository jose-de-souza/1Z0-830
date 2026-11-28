// expect: output
// > scanned
// > 1
public class Trap04Fixed {
    public static void main(String[] args) {
        int scans = 0;
        while (true) {
            scans++;
            System.out.println("scanned");
            break;
        }
        System.out.println(scans);
    }
}
