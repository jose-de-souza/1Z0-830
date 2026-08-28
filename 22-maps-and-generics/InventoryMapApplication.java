import java.util.LinkedHashMap;
import java.util.Map;

/** Runs typed inventory map lookups and updates. */
public final class InventoryMapApplication {
    private InventoryMapApplication() {
    }

    public static void main(String[] args) {
        var ledger = new InventoryLedger();
        System.out.println("Record KB previous: " + ledger.record("KB-21", 10));
        System.out.println("Record KB previous: " + ledger.record("KB-21", 12));
        System.out.println("Missing default: " + ledger.snapshot().getOrDefault("MS-10", 0));
        System.out.println("Put-if-absent KB: " + ledger.recordIfMissing("KB-21", 99));
        System.out.println("Put-if-absent MS: " + ledger.recordIfMissing("MS-10", 4));
        System.out.println("Replace MS previous: " + ledger.replace("MS-10", 5));
        System.out.println("Conditional replace: " + ledger.replace("MS-10", 5, 6));

        System.out.println("Initialize CB: " + ledger.initialize("CB-7", 3));
        System.out.println("Reserve KB: " + ledger.reserve("KB-21", 2));
        System.out.println("Adjust new HD: " + ledger.adjust("HD-5", 2));
        System.out.println("Receive KB: " + ledger.receive("KB-21", 5));
        System.out.println("Remove CB result: " + ledger.removeWithCompute("CB-7"));
        ledger.adjust("MS-10", -20);
        ledger.normalizeNonnegative();
        System.out.println("Entries: " + ledger.entries());
        System.out.println("Generic read KB: " + MapLookup.read(ledger.snapshot(), "KB-21"));

        Map<String, String> locations = new LinkedHashMap<>();
        locations.put("KB-21", null);
        System.out.println("Mapped null: " + locations.getOrDefault("KB-21", "UNKNOWN")
                + "/" + locations.containsKey("KB-21"));
        System.out.println("Absent: " + locations.getOrDefault("MS-10", "UNKNOWN")
                + "/" + locations.containsKey("MS-10"));
    }
}