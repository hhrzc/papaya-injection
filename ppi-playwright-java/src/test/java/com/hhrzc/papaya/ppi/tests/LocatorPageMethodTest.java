package com.hhrzc.papaya.ppi.tests;

import com.hhrzc.papaya.ppi.core.PlaywrightHandler;
import com.hhrzc.papaya.ppi.exceptions.PageMissingException;
import com.hhrzc.papaya.ppi.exceptions.PageProviderMissingException;
import com.hhrzc.papaya.ppi.model.LocatorSupplier;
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

import static com.hhrzc.papaya.ppi.core.PlaywrightPapaya.PAPAYA;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/** Page methods returning Locator: built like LocatorSupplier, bound to PAPAYA.page() at call time, registered. */
class LocatorPageMethodTest {

    private PapayaPage papayaPage;
    private Page page;

    @BeforeEach
    void init() {
        papayaPage = PpiIgniter.ignite(PapayaPage.class, PlaywrightHandler.class, "dev");
        page = mock(Page.class);
        when(page.locator(anyString())).thenAnswer(i -> mock(Locator.class));
        PAPAYA.setPageProvider(() -> page);
    }

    @AfterEach
    void clear() {
        PAPAYA.clearPageProvider();
    }

    @Test
    void returnsTheRealLocator_registeredWithNameKeySelector() {
        Locator real = mock(Locator.class);
        when(page.locator("input#search")).thenReturn(real);

        Locator locator = papayaPage.searchQuery();

        Assertions.assertSame(real, locator);
        Assertions.assertEquals("searchQuery", PAPAYA.nameOf(locator));
        Assertions.assertEquals("search-query", PAPAYA.keyOf(locator));
        Assertions.assertEquals("input#search", PAPAYA.selectorOf(locator));
    }

    @Test
    void paramAndSensorName() {
        Locator row = papayaPage.rowByIndex(3);

        verify(page).locator("//li[3]");
        Assertions.assertEquals("Row", PAPAYA.nameOf(row));
        Assertions.assertEquals("row-by-index", PAPAYA.keyOf(row));
        Assertions.assertEquals("//li[3]", PAPAYA.selectorOf(row));
    }

    @Test
    void stageKey() {
        Locator submit = papayaPage.submit();

        verify(page).locator("button.dev");
        Assertions.assertEquals("submit", PAPAYA.keyOf(submit));
        Assertions.assertEquals("button.dev", PAPAYA.selectorOf(submit));
    }

    @Test
    void literal_keyIsPageDotMethod() {
        Locator bold = papayaPage.bold();

        Assertions.assertEquals("bold", PAPAYA.nameOf(bold));
        Assertions.assertEquals("PapayaPage.bold", PAPAYA.keyOf(bold));
        Assertions.assertEquals("b", PAPAYA.selectorOf(bold));
    }

    @Test
    void getByAnnotation_andPostfix() {
        Locator all = mock(Locator.class);
        Locator second = mock(Locator.class);
        when(page.getByRole(eq(AriaRole.LISTITEM), any(Page.GetByRoleOptions.class))).thenReturn(all);
        when(all.nth(1)).thenReturn(second);

        Locator items = papayaPage.items();
        Assertions.assertSame(all, items);
        Assertions.assertEquals("List item", PAPAYA.nameOf(items));
        Assertions.assertEquals("PapayaPage.items", PAPAYA.keyOf(items));   // @ByRole without a name
        Assertions.assertEquals("getByRole(LISTITEM)", PAPAYA.selectorOf(items));

        Locator row = papayaPage.row(1);
        Assertions.assertSame(second, row);
        Assertions.assertEquals("getByRole(LISTITEM) -> nth(1)", PAPAYA.selectorOf(row));
        Assertions.assertEquals("PapayaPage.item", PAPAYA.keyOf(row));
    }

    @Test
    void defaultMethod_returningARegisteredLocator_keepsItsEntry() {
        Locator all = mock(Locator.class);
        Locator first = mock(Locator.class);
        when(page.getByRole(eq(AriaRole.LISTITEM), any(Page.GetByRoleOptions.class))).thenReturn(all);
        when(all.nth(0)).thenReturn(first);

        Locator row = papayaPage.firstRow();

        Assertions.assertSame(first, row);
        Assertions.assertEquals("item", PAPAYA.nameOf(row));          // not "row" / "firstRow"
        Assertions.assertEquals("PapayaPage.item", PAPAYA.keyOf(row));
        Assertions.assertEquals("getByRole(LISTITEM) -> nth(0)", PAPAYA.selectorOf(row));
    }

    @Test
    void defaultMethod_buildingANewLocator_isRegisteredByMethodName() {
        Locator all = mock(Locator.class);
        Locator second = mock(Locator.class);
        Locator bold = mock(Locator.class);
        when(page.getByRole(eq(AriaRole.LISTITEM), any(Page.GetByRoleOptions.class))).thenReturn(all);
        when(all.nth(1)).thenReturn(second);
        when(second.locator("b")).thenReturn(bold);

        Locator result = papayaPage.rowBold(1);

        Assertions.assertSame(bold, result);
        Assertions.assertEquals("rowBold", PAPAYA.nameOf(result));
        Assertions.assertEquals("PapayaPage.rowBold", PAPAYA.keyOf(result));
        Assertions.assertEquals(bold.toString(), PAPAYA.selectorOf(result));
    }

    @Test
    void everyPapayaLocator_hasAKey() {
        Locator all = mock(Locator.class);
        when(page.getByRole(eq(AriaRole.LISTITEM), any(Page.GetByRoleOptions.class))).thenReturn(all);
        when(all.nth(anyInt())).thenAnswer(i -> {
            Locator nth = mock(Locator.class);
            when(nth.locator(anyString())).thenAnswer(j -> mock(Locator.class));
            return nth;
        });

        for (Locator locator : new Locator[]{papayaPage.searchQuery(), papayaPage.rowByIndex(1), papayaPage.submit(),
                papayaPage.bold(), papayaPage.items(), papayaPage.row(1), papayaPage.firstRow(), papayaPage.rowBold(1)}) {
            Assertions.assertNotNull(PAPAYA.keyOf(locator), PAPAYA.nameOf(locator));
        }
    }

    @Test
    void unregisteredLocator() {
        Locator plain = mock(Locator.class);

        Assertions.assertEquals(plain.toString(), PAPAYA.nameOf(plain));
        Assertions.assertNull(PAPAYA.keyOf(plain));
        Assertions.assertNull(PAPAYA.selectorOf(plain));
    }

    @Test
    void providerIsCalledOnEveryCall() {
        Page other = mock(Page.class);
        AtomicInteger calls = new AtomicInteger();
        PAPAYA.setPageProvider(() -> calls.incrementAndGet() == 1 ? page : other);

        papayaPage.searchQuery();
        papayaPage.searchQuery();

        Assertions.assertEquals(2, calls.get());
        verify(page).locator("input#search");
        verify(other).locator("input#search");
    }

    @Test
    void noProvider_clearError() {
        PAPAYA.clearPageProvider();
        PageProviderMissingException e =
                Assertions.assertThrows(PageProviderMissingException.class, papayaPage::searchQuery);
        Assertions.assertTrue(e.getMessage().contains("PAPAYA.setPageProvider"), e.getMessage());
    }

    @Test
    void providerReturnsNull_clearError() {
        PAPAYA.setPageProvider(() -> null);
        PageMissingException e = Assertions.assertThrows(PageMissingException.class, papayaPage::searchQuery);
        Assertions.assertTrue(e.getMessage().contains("returned null"), e.getMessage());
        Assertions.assertInstanceOf(IllegalStateException.class, e);
    }

    @Test
    void nullProvider_isRejected() {
        PageProviderMissingException e = Assertions.assertThrows(PageProviderMissingException.class,
                () -> PAPAYA.setPageProvider(null));
        Assertions.assertTrue(e.getMessage().contains("clearPageProvider"), e.getMessage());
        papayaPage.searchQuery();                                   // the previous provider is kept
        verify(page).locator("input#search");
    }

    @Test
    void twoThreads_getTheirOwnPage() throws InterruptedException {
        ThreadLocal<Page> pages = new ThreadLocal<>();
        PAPAYA.setPageProvider(pages::get);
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
        PAPAYA.clearPageProvider();
        LocatorSupplier supplier = papayaPage.searchQuerySupplier();
        supplier.apply(page);
        verify(page).locator("input#search");
        Assertions.assertEquals("searchQuerySupplier", supplier.getVariableName());
        Assertions.assertEquals("input#search", supplier.getSelectorValue());
    }

    @Test
    void wrongReturnType_failsFast() {
        IllegalStateException e = Assertions.assertThrows(IllegalStateException.class, papayaPage::wrongReturnType);
        Assertions.assertTrue(e.getMessage().contains("Expected LocatorSupplier or Locator"), e.getMessage());
    }
}
