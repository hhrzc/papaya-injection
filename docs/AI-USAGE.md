# Papaya Injection — rules for AI assistants (Playwright, 0.6.0)

Use these rules when you write or change page objects and tests that use Papaya Injection.

## Setup (once per test run / test class)

```java
import static com.hhrzc.papaya.ppi.core.PlaywrightPapaya.PAPAYA;

PAPAYA.setPageProvider(() -> page);            // single-threaded
PAPAYA.setPageProvider(PAGE::get);             // parallel: static ThreadLocal<Page> PAGE
```

`PAPAYA.page()` calls the provider on every page-method call. Without a provider, page methods that return
`Locator` throw `PageProviderMissingException`; if the provider returns `null`, `PageMissingException`.
`setPageProvider(null)` is rejected: call `PAPAYA.clearPageProvider()` in teardown instead.

## Page interface

```java
@Telemetry("home-page.telemetry")              // keys: search-query=input#search, row-by-index=//li[{index}]
public interface HomePage {

    @Sensor("search-query")
    Locator searchQuery();

    @Sensor(value = "row-by-index", name = "Row")
    Locator rowByIndex(@Param("index") int index);

    @ByRole(role = AriaRole.LISTITEM)
    Locator item(PostfixLocator postfix);

    default Locator row(int index) {           // default methods run their own body
        return item(l -> l.nth(index));
    }

    default Locator rowLink(int index) {       // compose child elements
        return row(index).locator("a");
    }
}
```

## Usage in tests

```java
homePage.searchQuery().fill("papaya");
homePage.rowLink(0).click();
assertThat(homePage.row(1)).hasText("Papaya");
log.info("Click '{}'", PAPAYA.nameOf(homePage.rowLink(0)));
```

## Rules

- Return `Locator` (the real Playwright locator for `PAPAYA.page()`) or `LocatorSupplier` (call `.apply(page)` yourself).
  No other return type is allowed.
- **Never store a `Locator` or a `Page` in a field.** Call the page method where you need the element;
  it resolves the current page each time.
- Every abstract page method needs exactly one locating annotation (`@Sensor` or one `@By...`).
- `{param}` placeholders need a matching `@Param("param")` argument (`String` or `int`).
- At most one `PostfixLocator` argument per method.
- For logs and reports use `PAPAYA.nameOf(locator)`, `PAPAYA.keyOf(locator)` (telemetry key, or `Page.method` when the selector is not from `.telemetry`)
  and `PAPAYA.selectorOf(locator)` (a description, not necessarily a selector you can pass to `page.locator()`).
  They work for locators returned by page methods (also `default` ones); for any other locator `nameOf` is
  `toString()` and the others are `null`.
- Returned locators are genuine Playwright locators: use them with `assertThat`, `and`, `or`, `locator(Locator)`,
  `filter(has/hasNot)`, `dragTo` like any other.
