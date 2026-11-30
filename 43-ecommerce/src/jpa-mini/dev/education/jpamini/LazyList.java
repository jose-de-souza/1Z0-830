package dev.education.jpamini;

import java.util.AbstractList;
import java.util.List;
import java.util.function.Supplier;

/**
 * A list that runs its query the first time somebody looks into it. An entity read with
 * FetchType.LAZY gets one of these in place of its related rows.
 */
final class LazyList<E> extends AbstractList<E> {
    private final Supplier<List<E>> query;
    private List<E> loaded;

    LazyList(Supplier<List<E>> query) {
        this.query = query;
    }

    private synchronized List<E> loaded() {
        if (loaded == null) {
            loaded = query.get();
        }
        return loaded;
    }

    @Override
    public E get(int index) {
        return loaded().get(index);
    }

    @Override
    public int size() {
        return loaded().size();
    }
}
