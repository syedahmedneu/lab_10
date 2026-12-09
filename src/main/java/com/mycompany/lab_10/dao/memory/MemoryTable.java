package com.mycompany.lab_10.dao.memory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.LongFunction;
import java.util.function.Predicate;
import java.util.function.ToLongFunction;

/**
 * Thread-safe keyed storage shared by the in-memory DAOs.
 *
 * @param <T> row type
 * @author syedahmed
 * @version 1.0
 */
class MemoryTable<T> {

    private final Map<Long, T> rows = new LinkedHashMap<>();
    private final ToLongFunction<T> idOf;
    private long next = 1;

    MemoryTable(ToLongFunction<T> idOf) {
        this.idOf = idOf;
    }

    synchronized T insert(T row, java.util.function.BiFunction<T, Long, T> withId) {
        T saved = withId.apply(row, next++);
        rows.put(idOf.applyAsLong(saved), saved);
        return saved;
    }

    synchronized void put(T row) {
        rows.put(idOf.applyAsLong(row), row);
    }

    synchronized Optional<T> get(long id) {
        return Optional.ofNullable(rows.get(id));
    }

    synchronized List<T> where(Predicate<T> filter) {
        List<T> out = new ArrayList<>();
        for (T r : rows.values()) {
            if (filter.test(r)) {
                out.add(r);
            }
        }
        return out;
    }
}
