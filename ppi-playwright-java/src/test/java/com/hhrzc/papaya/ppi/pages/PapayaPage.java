package com.hhrzc.papaya.ppi.pages;

import com.hhrzc.papaya.ppi.annotations.Param;
import com.hhrzc.papaya.ppi.annotations.Sensor;
import com.hhrzc.papaya.ppi.annotations.Telemetry;
import com.hhrzc.papaya.ppi.model.LocatorSupplier;
import com.hhrzc.papaya.ppi.model.PapayaLocator;
import com.hhrzc.papaya.ppi.model.PostfixLocator;
import com.hhrzc.papaya.ppi.playwright.annotations.ByRole;
import com.microsoft.playwright.options.AriaRole;

@Telemetry("papaya-page.telemetry")
public interface PapayaPage {

    @Sensor("search-query")
    PapayaLocator searchQuery();

    @Sensor(value = "row-by-index", name = "Row")
    PapayaLocator rowByIndex(@Param("index") int index);

    @Sensor("submit")
    PapayaLocator submit();                                 // %dev.submit with stage "dev"

    @Sensor("$b")
    PapayaLocator bold();

    @ByRole(role = AriaRole.LISTITEM, description = "List item")
    PapayaLocator items();

    @ByRole(role = AriaRole.LISTITEM)
    PapayaLocator item(PostfixLocator postfix);

    default PapayaLocator row(int index) {
        return item(l -> l.nth(index));
    }

    default PapayaLocator firstRow() {
        return row(0);
    }

    @Sensor("search-query")
    LocatorSupplier searchQuerySupplier();

    @Sensor("search-query")
    String wrongReturnType();
}
