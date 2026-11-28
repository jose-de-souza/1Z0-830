// expect: does not compile
// message: Collection<String> b = new HashMap<String, String>();
// message: List<String> c = new HashSet<String>();
// message: SequencedCollection<String> g = new HashSet<String>();
// message: 3 errors
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.SequencedCollection;
import java.util.Set;
import java.util.TreeSet;

public class Q06 {
    public static void main(String[] args) {
        Collection<String> a = new ArrayList<>();
        Collection<String> b = new HashMap<String, String>();
        List<String> c = new HashSet<String>();
        Set<String> d = new TreeSet<>();
        Queue<String> e = new ArrayDeque<>();
        Iterable<String> f = new HashSet<>();
        SequencedCollection<String> g = new HashSet<String>();
        SequencedCollection<String> h = new TreeSet<>();
        System.out.println("" + a + b + c + d + e + f + g + h);
    }
}
