package com.hhrzc.papaya.ppi.pages;

import com.hhrzc.papaya.ppi.annotations.Param;
import com.hhrzc.papaya.ppi.annotations.Sensor;
import com.hhrzc.papaya.ppi.annotations.Telemetry;
import com.hhrzc.papaya.ppi.model.LocatorSupplier;
import com.hhrzc.papaya.ppi.model.PostfixLocator;
import com.hhrzc.papaya.ppi.playwright.annotations.ByRole;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.AriaRole;

@Telemetry("papaya-page.telemetry")
public interface PapayaPage {

    @Sensor("search-query")
    Locator searchQuery();

    @Sensor(value = "row-by-index", name = "Row")
    Locator rowByIndex(@Param("index") int index);

    @Sensor("submit")
    Locator submit();                                       // %dev.submit with stage "dev"

    @Sensor("$b")
    Locator bold();

    @ByRole(role = AriaRole.LISTITEM, description = "List item")
    Locator items();

    @ByRole(role = AriaRole.LISTITEM)
    Locator item(PostfixLocator postfix);

    /** Returns the locator item(...) already registered: keeps item's entry. */
    default Locator row(int index) {
        return item(l -> l.nth(index));
    }

    default Locator firstRow() {
        return row(0);
    }

    /** Builds a new child locator: registered by this method's name. */
    default Locator rowBold(int index) {
        return row(index).locator("b");
    }

    @Sensor("search-query")
    LocatorSupplier searchQuerySupplier();

    @Sensor("search-query")
    String wrongReturnType();
}
