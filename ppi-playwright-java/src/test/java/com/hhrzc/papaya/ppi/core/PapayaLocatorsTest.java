package com.hhrzc.papaya.ppi.core;

import com.hhrzc.papaya.ppi.model.PapayaLocator;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.PlaywrightException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.invocation.Invocation;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

/** The PapayaLocator proxy: covers every Locator method by reflection, so new Playwright methods are not missed. */
class PapayaLocatorsTest {

    private static List<Method> locatorMethods() {
        return Arrays.stream(Locator.class.getMethods())
                .filter(m -> !Modifier.isStatic(m.getModifiers()))
                .toList();
    }

    @Test
    void everyLocatorReturningMethod_isOverriddenWithPapayaLocator() {
        List<String> missing = new ArrayList<>();
        for (Method m : locatorMethods()) {
            if (m.getReturnType() != Locator.class) continue;
            try {
                Method own = PapayaLocator.class.getDeclaredMethod(m.getName(), m.getParameterTypes());
                if (own.getReturnType() != PapayaLocator.class) missing.add(m.toString());
            } catch (NoSuchMethodException e) {
                missing.add(m.toString());
            }
        }
        Assertions.assertTrue(missing.isEmpty(), "Add covariant overrides to PapayaLocator for: " + missing);
    }

    @Test
    void everyLocatorMethod_isDelegated() throws Exception {
        List<String> notDelegated = new ArrayList<>();
        for (Method m : locatorMethods()) {
            Locator delegate = mock(Locator.class);
            PapayaLocator wrapper = PapayaLocators.wrap(delegate, "n", "s");

            Object result = m.invoke(wrapper, dummyArgs(m));

            boolean called = mockingDetails(delegate).getInvocations().stream()
                    .map(Invocation::getMethod)
                    .anyMatch(i -> i.getName().equals(m.getName())
                            && Arrays.equals(i.getParameterTypes(), m.getParameterTypes()));
            if (!called) notDelegated.add(m.toString());
            if (m.getReturnType() == Locator.class) {
                Assertions.assertNull(result, "null result stays null: " + m);   // mock returns null
            }
        }
        Assertions.assertTrue(notDelegated.isEmpty(), "Not delegated: " + notDelegated);
    }

    @Test
    void locatorResults_areWrappedForEveryLocatorReturningMethod() throws Exception {
        for (Method m : locatorMethods()) {
            if (m.getReturnType() != Locator.class) continue;
            Locator delegate = mock(Locator.class, inv ->
                    inv.getMethod().getReturnType() == Locator.class ? mock(Locator.class) : null);
            Object result = m.invoke(PapayaLocators.wrap(delegate, "parent", "sel"), dummyArgs(m));
            Assertions.assertInstanceOf(PapayaLocator.class, result, m.toString());
            Assertions.assertEquals("parent." + m.getName(), ((PapayaLocator) result).getName());
            Assertions.assertTrue(((PapayaLocator) result).getSelector().startsWith("sel >> " + m.getName() + "("));
        }
    }

    @Test
    void chainedSelector() {
        Locator delegate = mock(Locator.class);
        Locator child = mock(Locator.class);
        when(delegate.nth(2)).thenReturn(child);

        PapayaLocator third = PapayaLocators.wrap(delegate, "rows", "li").nth(2);

        Assertions.assertEquals("rows.nth", third.getName());
        Assertions.assertEquals("li >> nth(2)", third.getSelector());
        Assertions.assertSame(child, PapayaLocators.unwrap(third));
    }

    @Test
    void delegateException_arrivesUnwrapped() {
        Locator delegate = mock(Locator.class);
        PlaywrightException boom = new PlaywrightException("Timeout 30000ms exceeded");
        doThrow(boom).when(delegate).click();

        PlaywrightException thrown = Assertions.assertThrows(PlaywrightException.class,
                () -> PapayaLocators.wrap(delegate, "n", "s").click());
        Assertions.assertSame(boom, thrown);
    }

    @Test
    void papayaArguments_reachPlaywrightAsRealLocators() {
        Locator delegate = mock(Locator.class);
        Locator otherReal = mock(Locator.class);
        PapayaLocator other = PapayaLocators.wrap(otherReal, "other", "o");
        PapayaLocator wrapper = PapayaLocators.wrap(delegate, "n", "s");

        wrapper.and(other);
        wrapper.or(other);
        wrapper.locator(other);
        wrapper.dragTo(other);
        wrapper.filter(new Locator.FilterOptions().setHas(other).setHasNot(other));
        wrapper.locator("li", new Locator.LocatorOptions().setHas(other));

        verify(delegate).and(otherReal);
        verify(delegate).or(otherReal);
        verify(delegate).locator(otherReal);
        verify(delegate).dragTo(otherReal);
        verify(delegate).filter(argThat((Locator.FilterOptions o) -> o.has == otherReal && o.hasNot == otherReal));
        verify(delegate).locator(eq("li"), argThat((Locator.LocatorOptions o) -> o.has == otherReal));
    }

    @Test
    void equalsHashCodeToString() {
        Locator delegate = mock(Locator.class);
        PapayaLocator a = PapayaLocators.wrap(delegate, "name", "sel");
        PapayaLocator b = PapayaLocators.wrap(delegate, "name", "sel");

        Assertions.assertEquals(a, a);
        Assertions.assertNotEquals(a, b);
        Assertions.assertEquals(System.identityHashCode(a), a.hashCode());
        Assertions.assertEquals("name [sel]", a.toString());
        verifyNoInteractions(delegate);
    }

    private static Object[] dummyArgs(Method m) {
        Class<?>[] types = m.getParameterTypes();
        Object[] args = new Object[types.length];
        for (int i = 0; i < types.length; i++) {
            Class<?> t = types[i];
            if (t == int.class) args[i] = 0;
            else if (t == double.class) args[i] = 0d;
            else if (t == boolean.class) args[i] = false;
            else if (t == long.class) args[i] = 0L;
            else if (t.isPrimitive()) throw new IllegalStateException("Add a dummy for " + t);
        }
        return args;
    }
}
