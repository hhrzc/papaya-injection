package unit;

import com.hhrzc.papaya.ppi.core.Papaya;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class PapayaRegistryTest {

    /** A minimal driver-specific Papaya, like PlaywrightPapaya. */
    private static final class TestPapaya extends Papaya<Object> {
        Object add(Object element, String name, String key, String selector) {
            return register(element, name, key, selector);
        }

        boolean has(Object element) {
            return isRegistered(element);
        }
    }

    @Test
    void registeredElement() {
        TestPapaya papaya = new TestPapaya();
        Object element = new Object();

        Assertions.assertSame(element, papaya.add(element, "Search", "search-query", "input#search"));
        Assertions.assertTrue(papaya.has(element));
        Assertions.assertEquals("Search", papaya.nameOf(element));
        Assertions.assertEquals("search-query", papaya.keyOf(element));
        Assertions.assertEquals("input#search", papaya.selectorOf(element));
    }

    @Test
    void unregisteredElement() {
        TestPapaya papaya = new TestPapaya();
        Object element = new Object();

        Assertions.assertFalse(papaya.has(element));
        Assertions.assertEquals(element.toString(), papaya.nameOf(element));
        Assertions.assertNull(papaya.keyOf(element));
        Assertions.assertNull(papaya.selectorOf(element));
        Assertions.assertEquals("null", papaya.nameOf(null));
    }

    @Test
    void instancesHaveTheirOwnRegistry() {
        TestPapaya one = new TestPapaya();
        TestPapaya two = new TestPapaya();
        Object element = new Object();
        one.add(element, "n", null, "s");

        Assertions.assertFalse(two.has(element));
    }
}
