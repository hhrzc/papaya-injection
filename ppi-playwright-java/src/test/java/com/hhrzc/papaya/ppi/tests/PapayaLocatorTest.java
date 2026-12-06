package com.hhrzc.papaya.ppi.tests;

import com.hhrzc.papaya.ppi.core.Papaya;
import com.hhrzc.papaya.ppi.core.PlaywrightHandler;
import com.hhrzc.papaya.ppi.exceptions.PageMissingException;
import com.hhrzc.papaya.ppi.exceptions.PageProviderMissingException;
import com.hhrzc.papaya.ppi.model.LocatorSupplier;
import com.hhrzc.papaya.ppi.model.PapayaLocator;
import com.hhrzc.papaya.ppi.pages.PapayaPage;
import com.hhrzc.papaya.ppi.utils.PpiIgniter;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/** Page methods returning PapayaLocator: built like LocatorSupplier, bound to Papaya.page() at call time. */
class PapayaLocatorTest {

    private PapayaPage papayaPage;
    private Page page;

    @BeforeEach
    void init() {
        papayaPage = PpiIgniter.ignite(PapayaPage.class, PlaywrightHandler.class, "dev");
        page = mock(Page.class);
        when(page.locator(anyString())).thenAnswer(i -> mock(Locator.class));
        Papaya.setPageProvider(() -> page);
    }

    @AfterEach
    void clear() {
        Papaya.clearPageProvider();
    }

    @Test
    void returnsWrappedLocator_withNameAndSelector() {
        PapayaLocator locator = papayaPage.searchQuery();

        verify(page).locator("input#search");
        Assertions.assertEquals("searchQuery", locator.getName());
        Assertions.assertEquals("input#search", locator.getSelector());
        Assertions.assertEquals("searchQuery [input#search]", locator.toString());
    }

    @Test
    void callsGoToTheRealLocator() {
        Locator real = mock(Locator.class);
        when(page.locator("input#search")).thenReturn(real);

        papayaPage.searchQuery().fill("papaya");

        verify(real).fill("papaya");
    }

    @Test
    void paramAndSensorName() {
        PapayaLocator row = papayaPage.rowByIndex(3);

        verify(page).locator("//li[3]");
        Assertions.assertEquals("Row", row.getName());
        Assertions.assertEquals("//li[3]", row.getSelector());
    }

    @Test
    void stageKey() {
        Assertions.assertEquals("button.dev", papayaPage.submit().getSelector());
        verify(page).locator("button.dev");
    }

    @Test
    void getByAnnotation_andPostfix() {
        Locator all = mock(Locator.class);
        Locator second = mock(Locator.class);
        when(page.getByRole(eq(AriaRole.LISTITEM), any(Page.GetByRoleOptions.class))).thenReturn(all);
        when(all.nth(1)).thenReturn(second);

        PapayaLocator items = papayaPage.items();
        Assertions.assertEquals("List item", items.getName());
        Assertions.assertEquals("getByRole(LISTITEM)", items.getSelector());

        PapayaLocator row = papayaPage.row(1);
        Assertions.assertEquals("getByRole(LISTITEM) -> nth(1)", row.getSelector());
        row.click();
        verify(second).click();
    }

    @Test
    void chainedCalls_returnPapayaLocator() {
        Locator real = mock(Locator.class);
        Locator child = mock(Locator.class);
        Locator first = mock(Locator.class);
        Locator filtered = mock(Locator.class);
        when(page.locator("input#search")).thenReturn(real);
        when(real.locator("span")).thenReturn(child);
        when(child.first()).thenReturn(first);
        when(first.filter(any(Locator.FilterOptions.class))).thenReturn(filtered);

        PapayaLocator result = papayaPage.searchQuery().locator("span").first()
                .filter(new Locator.FilterOptions().setHasText("x"));

        Assertions.assertEquals("searchQuery.locator.first.filter", result.getName());
        Assertions.assertTrue(result.getSelector().startsWith("input#search >> locator(\"span\") >> first() >> filter("),
                result.getSelector());
        result.click();
        verify(filtered).click();
    }

    @Test
    void defaultMethod_runsItsBody_andComposes() {
        Locator all = mock(Locator.class);
        Locator first = mock(Locator.class);
        when(page.getByRole(eq(AriaRole.LISTITEM), any(Page.GetByRoleOptions.class))).thenReturn(all);
        when(all.nth(0)).thenReturn(first);

        PapayaLocator row = papayaPage.firstRow();

        Assertions.assertEquals("item", row.getName());
        Assertions.assertEquals("getByRole(LISTITEM) -> nth(0)", row.getSelector());
        row.click();
        verify(first).click();
    }

    @Test
    void providerIsCalledOnEveryCall() {
        Page other = mock(Page.class);
        AtomicInteger calls = new AtomicInteger();
        Papaya.setPageProvider(() -> calls.incrementAndGet() == 1 ? page : other);

        papayaPage.searchQuery();
        papayaPage.searchQuery();

        Assertions.assertEquals(2, calls.get());
        verify(page).locator("input#search");
        verify(other).locator("input#search");
    }

    @Test
    void noProvider_clearError() {
        Papaya.clearPageProvider();
        PageProviderMissingException e =
                Assertions.assertThrows(PageProviderMissingException.class, papayaPage::searchQuery);
        Assertions.assertTrue(e.getMessage().contains("Papaya.setPageProvider"), e.getMessage());
    }

    @Test
    void providerReturnsNull_clearError() {
        Papaya.setPageProvider(() -> null);
        PageMissingException e = Assertions.assertThrows(PageMissingException.class, papayaPage::searchQuery);
        Assertions.assertTrue(e.getMessage().contains("returned null"), e.getMessage());
    }

    @Test
    void nullProvider_isRejected() {
        PageProviderMissingException e = Assertions.assertThrows(PageProviderMissingException.class,
                () -> Papaya.setPageProvider(null));
        Assertions.assertTrue(e.getMessage().contains("clearPageProvider"), e.getMessage());
        papayaPage.searchQuery();                                   // the previous provider is kept
        verify(page).locator("input#search");
    }

    @Test
    void twoThreads_getTheirOwnPage() throws InterruptedException {
        ThreadLocal<Page> pages = new ThreadLocal<>();
        Papaya.setPageProvider(pages::get);
        Page page1 = mock(Page.class);
        Page page2 = mock(Page.class);
        AtomicReference<Throwable> failure = new AtomicReference<>();

        Thread t1 = new Thread(() -> { pages.set(page1); papayaPage.searchQuery(); });
        Thread t2 = new Thread(() -> { pages.set(page2); papayaPage.rowByIndex(2); });
        t1.setUncaughtExceptionHandler((t, e) -> failure.set(e));
        t2.setUncaughtExceptionHandler((t, e) -> failure.set(e));
        t1.start(); t2.start(); t1.join(); t2.join();

        Assertions.assertNull(failure.get());
        verify(page1).locator("input#search");
        verify(page1, never()).locator("//li[2]");
        verify(page2).locator("//li[2]");
        verify(page2, never()).locator("input#search");
    }

    @Test
    void locatorSupplier_unchanged_andDoesNotNeedProvider() {
        Papaya.clearPageProvider();
        LocatorSupplier supplier = papayaPage.searchQuerySupplier();
        supplier.apply(page);
        verify(page).locator("input#search");
    }

    @Test
    void wrongReturnType_failsFast() {
        IllegalStateException e = Assertions.assertThrows(IllegalStateException.class, papayaPage::wrongReturnType);
        Assertions.assertTrue(e.getMessage().contains("Expected LocatorSupplier or PapayaLocator"), e.getMessage());
    }
}
