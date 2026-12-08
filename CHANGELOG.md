## 0.6.0

### Added
-  A page method can now also return the real Playwright `Locator` for the current page, built exactly 
  like `LocatorSupplier` (`@Sensor`, `@By...`, `@Param`, `PostfixLocator`, stages). It works everywhere Playwright
  takes a `Locator`: `assertThat(...)`, `locator(...)`, `filter(has/hasNot)`, `and`, `or`, `dragTo`.
  `LocatorSupplier` (unchanged).
- `PlaywrightPapaya.PAPAYA` (`import static com.hhrzc.papaya.ppi.core.PlaywrightPapaya.PAPAYA`):
  `setPageProvider(Supplier<Page>)`, `clearPageProvider()` and `page()`. The provider is called on every
  page-method call (thread-safe; use a `ThreadLocal<Page>` for parallel tests). No provider (or a `null`
  provider) → `PageProviderMissingException`; the provider returns `null` → `PageMissingException`
  (both are `IllegalStateException`s).
- `PAPAYA.nameOf(locator)`, `keyOf(locator)`, `selectorOf(locator)` for logs and reports: the name
  (`@Sensor(name)` / description, else the method name), the telemetry key (or `Page.method` when the selector is not from `.telemetry`: `$literal`, getBy annotations
  without a key, `default` methods; never `null` for a Papaya locator) and the
  resolved selector (after `{param}` and stages). Unknown locators: `nameOf` = `toString()`, the others `null`.
  Locators are remembered by identity and weakly (garbage-collected locators are dropped).
- ppi-core: `Papaya<T>`, the driver-independent base of `PlaywrightPapaya`, and `IdentityWeakMap`.
- `default` methods in page interfaces run their own body and can compose other page methods
  (e.g. `row(0).locator("a")`). A new `Locator` they return is registered with the method name and the key `Page.method`.

### Changed
- A Playwright page method with a return type other than `LocatorSupplier` / `Locator`
  now fails with a clear error instead of a `ClassCastException`.

## 0.5.0

### Added
- Playwright locating annotations, as an alternative to `@Sensor` with string selectors:
  `@ByText`, `@ByLabel`, `@ByPlaceholder`, `@ByAltText`, `@ByTitle`, `@ByTestId`, `@ByRole`
  (with `level`, `checked`, `disabled`, `expanded`, `pressed`, `selected`, `includeHidden`) and `@ByAttribute`.
  Each one calls the matching Playwright `getBy...` method; options are annotation attributes with
  Playwright's defaults; `regex = true` uses a `Pattern`; `description` sets the name for logs.
- `value` works like in `@Sensor`: `""` = method name as key, `"$..."` = literal, otherwise a key in the
  .telemetry file; `{param}` placeholders and stages work as before. For `@ByRole`, `""` means "no name".
- Readable `getSelectorValue()` for the new annotations, e.g. `getByRole(BUTTON, name="Sign in", level=1)`.

### Changed
- A method with more than one locating annotation (for example `@Sensor` and `@ByText`) now fails with a clear error.
- Selenium pages report `@By...` annotations as "not supported by SeleniumHandler" instead of a missing `@Sensor`.

### Fixed
- `PpiOptions` is no longer frozen by Spring-created pages (only the plain-Java `ignite()` freezes it).

## 0.4.0

### Added
- Selenium: `WebElementsSupplier` for lists: a method returning it uses `driver.findElements(...)`
  and gives all matching elements (an empty list if none).

## 0.3.1

### Added
- Spring: `@ConfigTelemetry(stageFrom = "my.stage")` reads the stage from the Spring Environment
  (`application.properties`, profile files, `-D`, env).
- 
### Fixed
- Selenium: suppliers created from the same page no longer share the `By` type.
  An XPath supplier could be resolved as CSS when another method was called before `apply(driver)`.
- Selenium: postfixes written inline (`e -> e.findElement(By.xpath(...))`) are now described in
  `getSelectorValue()`. Before, only a `By` created outside the lambda was found.
- Selenium: `PostfixWebElement.defineSelectorValue(...)` text is now used in `getSelectorValue()`.
- Selenium: the "@Param annotation missing" error now reports the real parameter index (was always 0).
- An interface with an empty `@Telemetry` no longer loads the classpath folder listing as selectors.
- Missing `@Telemetry` on an ignited interface gives a clear error instead of a `NullPointerException`.

### Changed
- **Stage configuration is now code-only and off by default.** Turn stages on with
  `PpiOptions.setStageFrom("my.stage")` before the first `ignite()`, then set the stage with
  `-Dmy.stage=prod` or env `MY_STAGE=prod`.
- `setStageFrom()` called after the first `ignite()` with a different name now always fails
  with a clear message.
- The root `papaya-injection` artifact is no longer published (it contained no classes).
  Depend on `ppi-playwright-*` / `ppi-selenium-*` as before.

### Removed
- `-Dppi.stage.from` / env `PPI_STAGE_FROM` and `ppi.stage.from` in `ppi.properties`:
  use `PpiOptions.setStageFrom(...)` instead.
- The default stage variable `pi.stage`: without `setStageFrom(...)`, stages are off.
- `PpiOptions.dropStageFrom()` and the constants `STAGE_FROM_PROPERTY`, `DEFAULT_STAGE_FROM`, `CONFIG_FILE`.

## 0.3.0
- Added stage-specific selectors in `.telemetry` files (`%dev.key=...`, `%prod.key=...`).

## 0.2.0
- Added `getVariableName()` and `getSelectorValue()` to `LocatorSupplier` and `WebElementSupplier`
- Playwright postfix lambdas are described automatically in `getSelectorValue()`
- Added `PostfixWebElement.defineSelectorValue(...)` for describing Selenium postfixes
- Added `@Sensor(name = "...")` for overriding the variable name of a locator or element