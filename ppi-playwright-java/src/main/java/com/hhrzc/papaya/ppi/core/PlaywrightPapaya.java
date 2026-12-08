package com.hhrzc.papaya.ppi.core;

import com.hhrzc.papaya.ppi.exceptions.PageMissingException;
import com.hhrzc.papaya.ppi.exceptions.PageProviderMissingException;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

/**
 * Papaya for Playwright: where page methods returning {@link Locator} get the current {@link Page},
 * and where they register their name, telemetry key and selector.
 *
 * <pre>{@code
 * import static com.hhrzc.papaya.ppi.core.PlaywrightPapaya.PAPAYA;
 *
 * PAPAYA.setPageProvider(() -> page);        // once, e.g. in a base test
 * PAPAYA.setPageProvider(PAGE::get);         // parallel tests: a ThreadLocal<Page>
 * log.info("Click '{}'", PAPAYA.nameOf(loginPage.signIn()));
 * }</pre>
 *
 * <p>The provider is called on every page-method call; the {@link Page} is never cached.
 * Page methods return the real Playwright {@link Locator}: never store it (or the {@link Page}) in a field.
 */
public final class PlaywrightPapaya extends Papaya<Locator> {

    /** The one Playwright Papaya of this JVM, shared by all threads. */
    public static final PlaywrightPapaya PAPAYA = new PlaywrightPapaya();

    private volatile Supplier<Page> pageProvider;

    private PlaywrightPapaya() {
    }

    /**
     * Sets the page provider.
     *
     * @throws PageProviderMissingException if {@code provider} is {@code null} (use {@link #clearPageProvider()})
     */
    public void setPageProvider(@NotNull Supplier<Page> provider) {
        if (provider == null) {
            throw new PageProviderMissingException("PPI: the page provider must not be null. "
                    + "To remove the provider, call PAPAYA.clearPageProvider().");
        }
        pageProvider = provider;
    }

    /** Removes the page provider (e.g. after a test). */
    public void clearPageProvider() {
        pageProvider = null;
    }

    /**
     * The current page, from the provider.
     *
     * @throws PageProviderMissingException if no provider is set
     * @throws PageMissingException         if the provider returns {@code null}
     */
    @NotNull
    public Page page() {
        Supplier<Page> provider = pageProvider;
        if (provider == null) {
            throw new PageProviderMissingException("PPI: no page provider. Call PAPAYA.setPageProvider(...) "
                    + "before using page methods that return Locator.");
        }
        Page page = provider.get();
        if (page == null) {
            throw new PageMissingException("PPI: the page provider returned null. "
                    + "Make sure the Page is created before using page methods that return Locator.");
        }
        return page;
    }

    /** Engine only: registers a locator returned by a page method. */
    Locator registerLocator(Locator locator, String name, String key, String selector) {
        return locator == null ? null : register(locator, name, key, selector);
    }

    /** Engine only: registers a locator returned by a {@code default} page method, unless already registered. */
    Locator registerDefault(Locator locator, String name, String key) {
        return locator == null ? null : registerIfAbsent(locator, name, key, locator.toString());
    }
}
