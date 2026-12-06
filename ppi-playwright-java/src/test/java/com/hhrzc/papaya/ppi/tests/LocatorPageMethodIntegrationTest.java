package com.hhrzc.papaya.ppi.tests;

import com.hhrzc.papaya.ppi.core.PlaywrightHandler;
import com.hhrzc.papaya.ppi.pages.PapayaPage;
import com.hhrzc.papaya.ppi.utils.PpiIgniter;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;

import static com.hhrzc.papaya.ppi.core.PlaywrightPapaya.PAPAYA;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** Page methods returning Locator on a real (headless) Chromium page: genuine Playwright locators. */
class LocatorPageMethodIntegrationTest {

    private static Playwright playwright;
    private static Browser browser;
    private Page page;
    private final PapayaPage papayaPage = PpiIgniter.ignite(PapayaPage.class, PlaywrightHandler.class, "dev");

    @BeforeAll
    static void launch() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch();
    }

    @AfterAll
    static void close() {
        browser.close();
        playwright.close();
    }

    @BeforeEach
    void open() {
        page = browser.newPage();
        page.setContent("""
                <input id="search">
                <ul>
                  <li>Apple <b>sale</b></li>
                  <li>Papaya</li>
                  <li>Mango <b>sale</b></li>
                </ul>
                <button class="dev">Go</button>
                """);
        PAPAYA.setPageProvider(() -> page);
    }

    @AfterEach
    void closePage() {
        PAPAYA.clearPageProvider();
        page.close();
    }

    @Test
    void isAGenuinePlaywrightLocator() {
        Locator search = papayaPage.searchQuery();
        Assertions.assertFalse(Proxy.isProxyClass(search.getClass()));
        Assertions.assertTrue(search.getClass().getName().startsWith("com.microsoft.playwright."),
                search.getClass().getName());
    }

    @Test
    void playwrightAssertionsWork() {
        papayaPage.searchQuery().fill("papaya");
        assertThat(papayaPage.searchQuery()).hasValue("papaya");
        assertThat(papayaPage.submit()).hasText("Go");                   // %dev.submit
        assertThat(papayaPage.items()).hasCount(3);
    }

    @Test
    void composesWithPlainLocators() {
        Assertions.assertEquals(2, page.locator("ul").locator(papayaPage.bold()).count());
        Assertions.assertEquals(2, papayaPage.items()
                .filter(new Locator.FilterOptions().setHas(papayaPage.bold())).count());
        Assertions.assertEquals(1, papayaPage.items()
                .filter(new Locator.FilterOptions().setHasNot(papayaPage.bold())).count());
        Assertions.assertEquals(1, papayaPage.items().and(papayaPage.rowByIndex(2)).count());
        Assertions.assertEquals(2, papayaPage.firstRow().or(papayaPage.rowByIndex(2)).count());
        Assertions.assertEquals("sale", papayaPage.firstRow().locator(papayaPage.bold()).textContent());
    }

    @Test
    void defaultMethods_composeAndAreNamed() {
        Assertions.assertEquals("Apple sale", papayaPage.firstRow().innerText());
        Assertions.assertEquals("Papaya", papayaPage.rowByIndex(2).textContent());

        Locator bold = papayaPage.rowBold(2);
        assertThat(bold).hasText("sale");
        Assertions.assertEquals("rowBold", PAPAYA.nameOf(bold));
        Assertions.assertEquals("Row", PAPAYA.nameOf(papayaPage.rowByIndex(2)));
        Assertions.assertEquals("//li[2]", PAPAYA.selectorOf(papayaPage.rowByIndex(2)));
    }
}
