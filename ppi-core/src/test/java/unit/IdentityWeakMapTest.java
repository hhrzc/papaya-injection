package unit;

import com.hhrzc.papaya.ppi.utils.IdentityWeakMap;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

class IdentityWeakMapTest {

    @Test
    void equalButDistinctKeys_keepSeparateEntries() {
        IdentityWeakMap<String, Integer> map = new IdentityWeakMap<>();
        String a = new String("key");
        String b = new String("key");

        map.put(a, 1);
        map.put(b, 2);

        Assertions.assertEquals(2, map.size());
        Assertions.assertEquals(1, map.get(a));
        Assertions.assertEquals(2, map.get(b));
    }

    @Test
    void lookupWithEqualOtherObject_findsNothing() {
        IdentityWeakMap<String, Integer> map = new IdentityWeakMap<>();
        String a = new String("key");
        map.put(a, 1);

        Assertions.assertNull(map.get(new String("key")));
        Assertions.assertFalse(map.containsKey(new String("key")));
        Assertions.assertNull(map.get(null));
        Assertions.assertFalse(map.containsKey(null));
    }

    @Test
    void putReplaces_putIfAbsentKeepsFirst() {
        IdentityWeakMap<Object, String> map = new IdentityWeakMap<>();
        Object key = new Object();

        map.putIfAbsent(key, "first");
        map.putIfAbsent(key, "second");
        Assertions.assertEquals("first", map.get(key));

        map.put(key, "third");
        Assertions.assertEquals("third", map.get(key));
        Assertions.assertEquals(1, map.size());
    }

    @Test
    void nullKey_isRejected() {
        IdentityWeakMap<Object, String> map = new IdentityWeakMap<>();
        Assertions.assertThrows(IllegalArgumentException.class, () -> map.put(null, "x"));
    }

    @Test
    void entryDisappears_afterKeyIsCollected() throws InterruptedException {
        IdentityWeakMap<Object, String> map = new IdentityWeakMap<>();
        Object kept = new Object();
        map.put(kept, "kept");
        map.put(new Object(), "garbage");

        long deadline = System.currentTimeMillis() + 10_000;
        while (map.size() > 1 && System.currentTimeMillis() < deadline) {
            System.gc();
            Thread.sleep(20);
        }

        Assertions.assertEquals(1, map.size(), "best effort: GC did not clear the key in time");
        Assertions.assertEquals("kept", map.get(kept));
    }

    @Test
    void concurrentPutAndGet() throws Exception {
        IdentityWeakMap<Object, Integer> map = new IdentityWeakMap<>();
        ExecutorService pool = Executors.newFixedThreadPool(8);
        try {
            List<Future<Boolean>> results = new ArrayList<>();
            for (int t = 0; t < 8; t++) {
                results.add(pool.submit(() -> {
                    List<Object> keys = new ArrayList<>();
                    for (int i = 0; i < 1_000; i++) {
                        Object key = new Object();
                        keys.add(key);
                        map.put(key, i);
                    }
                    for (int i = 0; i < keys.size(); i++) {
                        if (map.get(keys.get(i)) != i) {
                            return false;
                        }
                    }
                    return true;
                }));
            }
            for (Future<Boolean> result : results) {
                Assertions.assertTrue(result.get());
            }
        } finally {
            pool.shutdownNow();
        }
    }
}
