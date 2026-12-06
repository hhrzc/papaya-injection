package com.hhrzc.papaya.ppi.tests;

import com.hhrzc.papaya.ppi.core.Papaya;
import com.hhrzc.papaya.ppi.core.PlaywrightHandler;
import com.hhrzc.papaya.ppi.model.PapayaLocator;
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

/** PapayaLocator on a real (headless) Chromium page with local HTML. */
class PapayaLocatorIntegrationTest {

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
        Papaya.setPageProvider(() -> page);
    }

    @AfterEach
    void closePage() {
        Papaya.clearPageProvider();
        page.close();
    }

    @Test
    void fillAndRead() {
        papayaPage.searchQuery().fill("papaya");
        Assertions.assertEquals("papaya", papayaPage.searchQuery().inputValue());
        Assertions.assertEquals("Go", papayaPage.submit().textContent());   // %dev.submit
    }

    @Test
    void defaultMethodsAndChaining() {
        Assertions.assertEquals("Apple sale", papayaPage.firstRow().innerText());
        Assertions.assertEquals("Papaya", papayaPage.rowByIndex(2).textContent());
        Assertions.assertEquals(3, papayaPage.items().count());
        Assertions.assertEquals("sale", papayaPage.row(2).locator("b").textContent());
    }

    @Test
    void papayaLocatorsComposeLikeLocators() {
        Assertions.assertEquals(2, papayaPage.items()
                .filter(new Locator.FilterOptions().setHas(papayaPage.bold())).count());
        Assertions.assertEquals(1, papayaPage.items()
                .filter(new Locator.FilterOptions().setHasNot(papayaPage.bold())).count());
        Assertions.assertEquals(1, papayaPage.items().and(papayaPage.rowByIndex(2)).count());
        Assertions.assertEquals(2, papayaPage.firstRow().or(papayaPage.rowByIndex(2)).count());
        Assertions.assertEquals("sale", papayaPage.firstRow().locator(papayaPage.bold()).textContent());
    }
}
