package com.hhrzc.papaya.ppi.core;

import com.hhrzc.papaya.ppi.exceptions.PageMissingException;
import com.hhrzc.papaya.ppi.exceptions.PageProviderMissingException;
import com.microsoft.playwright.Page;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

/**
 * Where {@link com.hhrzc.papaya.ppi.model.PapayaLocator} page methods get the current test's {@link Page}.
 *
 * <p>Set the provider once (e.g. in a base test): {@code Papaya.setPageProvider(() -> page);}
 * or, for parallel tests, {@code Papaya.setPageProvider(PAGE::get)} with a {@code ThreadLocal<Page>}.
 * The provider is called on every page-method call; the {@link Page} is never cached.
 */
public final class Papaya {

    private static volatile Supplier<Page> pageProvider;

    private Papaya() {
    }

    /**
     * Sets the page provider.
     *
     * @throws PageProviderMissingException if {@code provider} is {@code null} (use {@link #clearPageProvider()})
     */
    public static void setPageProvider(@NotNull Supplier<Page> provider) {
        if (provider == null) {
            throw new PageProviderMissingException("PPI: the page provider must not be null. "
                    + "To remove the provider, call Papaya.clearPageProvider().");
        }
        pageProvider = provider;
    }

    /** Removes the page provider (e.g. after a test). */
    public static void clearPageProvider() {
        pageProvider = null;
    }

    /**
     * The current page, from the provider.
     *
     * @throws PageProviderMissingException if no provider is set
     * @throws PageMissingException         if the provider returns {@code null}
     */
    @NotNull
    public static Page page() {
        Supplier<Page> provider = pageProvider;
        if (provider == null) {
            throw new PageProviderMissingException("PPI: no page provider. Call Papaya.setPageProvider(...) "
                    + "before using page methods that return PapayaLocator.");
        }
        Page page = provider.get();
        if (page == null) {
            throw new PageMissingException("PPI: the page provider returned null. "
                    + "Make sure the Page is created before using page methods that return PapayaLocator.");
        }
        return page;
    }
}
