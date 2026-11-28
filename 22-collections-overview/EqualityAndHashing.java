import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Shows what collections need from equals and hashCode. */
public class EqualityAndHashing {
    static class PlainSku {
        final String code;

        PlainSku(String code) {
            this.code = code;
        }
    }

    static class EqualsOnlySku {
        final String code;

        EqualsOnlySku(String code) {
            this.code = code;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof EqualsOnlySku sku && code.equals(sku.code);
        }

        @Override
        public int hashCode() {
            return System.identityHashCode(this);
        }
    }

    static class Sku {
        final String code;

        Sku(String code) {
            this.code = code;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Sku sku && code.equals(sku.code);
        }

        @Override
        public int hashCode() {
            return Objects.hash(code);
        }
    }

    record SkuRecord(String code) {
    }

    public static void main(String[] args) {
        List<Object> list = new ArrayList<>();
        Set<Object> set = new HashSet<>();
        Object[] samples = {new PlainSku("KB"), new EqualsOnlySku("KB"), new Sku("KB"), new SkuRecord("KB")};
        for (Object sample : samples) {
            list.add(sample);
            set.add(sample);
        }

        System.out.println("plain:       " + list.contains(new PlainSku("KB")) + " " + set.contains(new PlainSku("KB")));
        System.out.println("equals only: " + list.contains(new EqualsOnlySku("KB")) + " "
                + set.contains(new EqualsOnlySku("KB")));
        System.out.println("both:        " + list.contains(new Sku("KB")) + " " + set.contains(new Sku("KB")));
        System.out.println("record:      " + list.contains(new SkuRecord("KB")) + " "
                + set.contains(new SkuRecord("KB")));

        Set<Object> distinct = new HashSet<>();
        System.out.println(distinct.add(new Sku("MS")) + " " + distinct.add(new Sku("MS")) + " "
                + distinct.add(new PlainSku("MS")) + " " + distinct.add(new PlainSku("MS")) + " " + distinct.size());
    }
}
