package com.hhrzc.papaya.ppi.core;

import com.hhrzc.papaya.ppi.utils.IdentityWeakMap;

/**
 * Remembers where an element returned by a page method came from: its readable name, its telemetry key and
 * its resolved selector. Use it for logs and reports: {@code log.info("Click '{}'", PAPAYA.nameOf(locator))}.
 *
 * <p>One instance per driver type (e.g. {@code PlaywrightPapaya.PAPAYA}), shared by all threads.
 * Elements are kept by <b>identity</b> and <b>weakly</b>: an entry disappears when the element is
 * garbage-collected. Only the engine registers elements.
 *
 * @param <T> the element type: Playwright's {@code Locator}, Selenium's {@code WebElement}, ...
 */
@SuppressWarnings("PMD.AbstractClassWithoutAbstractMethod")   // abstract: only driver-specific subclasses exist
public abstract class Papaya<T> {

    /** What is known about a registered element. */
    public record Meta(String name, String key, String selector) {
    }

    private final IdentityWeakMap<T, Meta> registry = new IdentityWeakMap<>();

    /** Registers (or replaces) the data for this element object; returns the element unchanged. */
    protected final T register(T element, String name, String key, String selector) {
        registry.put(element, new Meta(name, key, selector));
        return element;
    }

    /** Registers the data for this element object only if it has none yet; returns the element unchanged. */
    protected final T registerIfAbsent(T element, String name, String key, String selector) {
        registry.putIfAbsent(element, new Meta(name, key, selector));
        return element;
    }

    /** {@code true} if this element object is registered. */
    protected final boolean isRegistered(T element) {
        return registry.containsKey(element);
    }

    /** The registered name ({@code @Sensor(name)} / description, else method name), else {@code element.toString()}. */
    public final String nameOf(T element) {
        Meta meta = registry.get(element);
        return meta == null ? String.valueOf(element) : meta.name();
    }

    /**
     * The telemetry key, or {@code Page.method} when the selector is not from .telemetry
     * ({@code $literal}, a getBy annotation without a key, a {@code default} method).
     * {@code null} only if the element is not registered.
     */
    public final String keyOf(T element) {
        Meta meta = registry.get(element);
        return meta == null ? null : meta.key();
    }

    /** The resolved selector (after {@code {param}} and stage resolution), or {@code null} if not registered. */
    public final String selectorOf(T element) {
        Meta meta = registry.get(element);
        return meta == null ? null : meta.selector();
    }
}
