// expect: output
// > true true true false
// > 3 [KB-21, MS-10] [O-1, O-2]
// > O-1 {O-1=PACKED, O-2=ACCEPTED} [O-2]
// > O-2 null {O-1=PACKED, O-2=PACKED}
// > 3 4 true
// > the snapshot cannot change
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class PackingBoard {
    record Line(String orderId, String sku) {
    }

    private final List<Line> lines = new ArrayList<>();
    private final Set<String> distinctSkus = new LinkedHashSet<>();
    private final Queue<String> waiting = new ArrayDeque<>();
    private final Map<String, String> states = new LinkedHashMap<>();

    boolean accept(String orderId, String sku) {
        Line line = new Line(orderId, sku);
        if (lines.contains(line)) {
            return false;
        }
        lines.add(line);
        distinctSkus.add(sku);
        if (!states.containsKey(orderId)) {
            waiting.offer(orderId);
            states.put(orderId, "ACCEPTED");
        }
        return true;
    }

    String packNext() {
        String orderId = waiting.poll();
        if (orderId != null) {
            states.put(orderId, "PACKED");
        }
        return orderId;
    }

    List<Line> lines() {
        return List.copyOf(lines);
    }

    public static void main(String[] args) {
        PackingBoard board = new PackingBoard();
        System.out.println(board.accept("O-1", "KB-21") + " " + board.accept("O-1", "MS-10") + " "
                + board.accept("O-2", "KB-21") + " " + board.accept("O-1", "KB-21"));
        System.out.println(board.lines.size() + " " + board.distinctSkus + " " + board.waiting);
        System.out.println(board.packNext() + " " + board.states + " " + board.waiting);
        System.out.println(board.packNext() + " " + board.packNext() + " " + board.states);

        List<Line> snapshot = board.lines();
        board.accept("O-3", "CB-7");
        System.out.println(snapshot.size() + " " + board.lines().size() + " "
                + snapshot.contains(new Line("O-2", "KB-21")));
        try {
            snapshot.clear();
        } catch (UnsupportedOperationException problem) {
            System.out.println("the snapshot cannot change");
        }
    }
}
