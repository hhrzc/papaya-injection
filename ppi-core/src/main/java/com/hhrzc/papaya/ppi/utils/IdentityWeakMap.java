package com.hhrzc.papaya.ppi.utils;

import java.lang.ref.Reference;
import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;

/**
 * A small map with <b>weak keys compared by identity</b> ({@code ==}), safe for concurrent use.
 *
 * <p>An entry disappears after its key is garbage-collected. Two different objects that are {@code equals}
 * keep separate entries. All methods are {@code synchronized}: one instance can be shared by all threads.
 *
 * @param <K> key type
 * @param <V> value type
 */
@SuppressWarnings({"PMD.AvoidSynchronizedAtMethodLevel", "PMD.UseConcurrentHashMap"})   // whole-map lock by design
public final class IdentityWeakMap<K, V> {

    private final Map<Object, V> entries = new HashMap<>();
    private final ReferenceQueue<K> queue = new ReferenceQueue<>();

    /** Associates {@code value} with exactly this {@code key} object. */
    public synchronized void put(K key, V value) {
        expunge();
        entries.put(new WeakKey<>(key, queue), value);
    }

    /** Puts the value only if this key object has no entry yet. */
    public synchronized void putIfAbsent(K key, V value) {
        expunge();
        if (!entries.containsKey(new LookupKey(key))) {
            entries.put(new WeakKey<>(key, queue), value);
        }
    }

    /** The value for exactly this key object, or {@code null}. */
    public synchronized V get(K key) {
        expunge();
        return key == null ? null : entries.get(new LookupKey(key));
    }

    /** {@code true} if this key object has an entry. */
    public synchronized boolean containsKey(K key) {
        expunge();
        return key != null && entries.containsKey(new LookupKey(key));
    }

    /** Number of live entries. */
    public synchronized int size() {
        expunge();
        return entries.size();
    }

    private void expunge() {
        for (Reference<? extends K> ref = queue.poll(); ref != null; ref = queue.poll()) {
            entries.remove(ref);   // a WeakKey equals only itself once cleared
        }
    }

    /** Referent of either key kind; identity hash computed once. */
    @SuppressWarnings("PMD.ImplicitFunctionalInterface")   // a key contract, not a lambda target
    private interface IdentityRef {
        Object referent();
    }

    private static final class WeakKey<K> extends WeakReference<K> implements IdentityRef {
        private final int hash;

        WeakKey(K key, ReferenceQueue<K> queue) {
            super(requireKey(key), queue);
            this.hash = System.identityHashCode(key);
        }

        @Override
        public Object referent() {
            return get();
        }

        @Override
        public int hashCode() {
            return hash;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof IdentityRef ref)) {
                return false;
            }
            Object mine = get();
            return mine != null && mine == ref.referent();
        }
    }

    /** Short-lived lookup key: no WeakReference is created for get/containsKey. */
    private record LookupKey(Object key) implements IdentityRef {

        @Override
        public Object referent() {
            return key;
        }

        @Override
        public int hashCode() {
            return System.identityHashCode(key);
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof IdentityRef ref && key == ref.referent();
        }
    }

    private static <K> K requireKey(K key) {
        if (key == null) {
            throw new IllegalArgumentException("PPI Fault: IdentityWeakMap key must not be null");
        }
        return key;
    }
}
