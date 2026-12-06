# Papaya Injection — rules for AI assistants (Playwright, 0.6.0)

Use these rules when you write or change page objects and tests that use Papaya Injection.

## Setup (once per test run / test class)

```java
Papaya.setPageProvider(() -> page);            // single-threaded
Papaya.setPageProvider(PAGE::get);             // parallel: static ThreadLocal<Page> PAGE
```

`Papaya.page()` calls the provider on every page-method call. Without a provider, page methods that return
`PapayaLocator` throw `PageProviderMissingException`; if the provider returns `null`, `PageMissingException`.
`setPageProvider(null)` is rejected: call `Papaya.clearPageProvider()` in teardown instead.

## Page interface

```java
@Telemetry("home-page.telemetry")              // keys: search-query=input#search, row-by-index=//li[{index}]
public interface HomePage {

    @Sensor("search-query")
    PapayaLocator searchQuery();

    @Sensor(value = "row-by-index", name = "Row")
    PapayaLocator rowByIndex(@Param("index") int index);

    @ByRole(role = AriaRole.LISTITEM)
    PapayaLocator item(PostfixLocator postfix);

    default PapayaLocator row(int index) {     // default methods run their own body
        return item(l -> l.nth(index));
    }

    default PapayaLocator rowLink(int index) { // compose child elements
        return row(index).locator("a");
    }
}
```

## Usage in tests

```java
homePage.searchQuery().fill("papaya");
homePage.rowLink(0).click();
assertThat(homePage.row(1)).hasText("Papaya");
```

## Rules

- Return `PapayaLocator` (bound to `Papaya.page()`) or `LocatorSupplier` (call `.apply(page)` yourself).
  No other return type is allowed.
- **Never store a `PapayaLocator` or a `Page` in a field.** Call the page method where you need the element;
  it resolves the current page each time.
- Every abstract page method needs exactly one locating annotation (`@Sensor` or one `@By...`).
- `{param}` placeholders need a matching `@Param("param")` argument (`String` or `int`).
- At most one `PostfixLocator` argument per method.
- `getName()` / `getSelector()` are for logs and reports; `getSelector()` is a description, not
  necessarily a selector you can pass to `page.locator()`.
- `PapayaLocator` can be passed to `and`, `or`, `locator(Locator)`, `filter(has/hasNot)`, `dragTo`.
